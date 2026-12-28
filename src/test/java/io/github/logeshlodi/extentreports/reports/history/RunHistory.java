package io.github.logeshlodi.extentreports.reports.history;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Reads JUnit XML results from several runs and answers the questions a dashboard answers: how the pass
 * rate moves, which tests are flaky, which broke in the latest run, and which are slowest.
 *
 * <p>JUnit XML is the one format nearly every tool writes (Surefire, Gradle, TestNG, Playwright, Cypress,
 * pytest) and every CI server reads, so a history built on it works for any of them.
 */
public final class RunHistory {

    /** How one test ended in one run. */
    public enum Outcome { PASSED, FAILED, SKIPPED }

    /** One test in one run. */
    public record TestResult(String id, Outcome outcome, double seconds, String message) {
    }

    /** One run: its name, when it started, and every test result in file order. */
    public record Run(String name, String timestamp, List<TestResult> results) {

        public long count(Outcome outcome) {
            return results.stream().filter(result -> result.outcome() == outcome).count();
        }

        /** Passed out of the tests that ran; skipped tests are left out, as most dashboards do. */
        public double passRate() {
            long ran = count(Outcome.PASSED) + count(Outcome.FAILED);
            return ran == 0 ? 0 : 100.0 * count(Outcome.PASSED) / ran;
        }
    }

    private final List<Run> runs;

    private RunHistory(List<Run> runs) {
        this.runs = List.copyOf(runs);
    }

    /** Reads the files in the order given: oldest run first. */
    public static RunHistory read(List<Path> files) throws IOException {
        List<Run> runs = new ArrayList<>();
        for (Path file : files) {
            try (InputStream in = Files.newInputStream(file)) {
                runs.add(parse(file.getFileName().toString().replaceFirst("\\.xml$", ""), in));
            }
        }
        return new RunHistory(runs);
    }

    public List<Run> runs() {
        return runs;
    }

    public Run latest() {
        return runs.get(runs.size() - 1);
    }

    /** Every test's outcomes across the runs, oldest first. A test missing from a run has no entry for it. */
    public Map<String, List<Outcome>> outcomesByTest() {
        Map<String, List<Outcome>> byTest = new LinkedHashMap<>();
        for (Run run : runs) {
            for (TestResult result : run.results()) {
                byTest.computeIfAbsent(result.id(), id -> new ArrayList<>()).add(result.outcome());
            }
        }
        return byTest;
    }

    /**
     * Tests that changed between passed and failed more than once: the classic sign of a flaky test
     * (a race, a timeout, shared data), not of a real change in the product. Skipped runs are ignored.
     */
    public List<String> flakyTests() {
        List<String> flaky = new ArrayList<>();
        outcomesByTest().forEach((id, outcomes) -> {
            List<Outcome> ran = outcomes.stream().filter(outcome -> outcome != Outcome.SKIPPED).toList();
            int flips = 0;
            for (int i = 1; i < ran.size(); i++) {
                if (ran.get(i) != ran.get(i - 1)) {
                    flips++;
                }
            }
            if (flips >= 2) {
                flaky.add(id);
            }
        });
        return flaky;
    }

    /** Tests that passed every earlier time they ran and failed in the latest run: look at these first. */
    public List<String> newFailures() {
        List<String> broken = new ArrayList<>();
        outcomesByTest().forEach((id, outcomes) -> {
            List<Outcome> ran = outcomes.stream().filter(outcome -> outcome != Outcome.SKIPPED).toList();
            if (ran.size() >= 2 && ran.get(ran.size() - 1) == Outcome.FAILED
                    && ran.subList(0, ran.size() - 1).stream().allMatch(outcome -> outcome == Outcome.PASSED)) {
                broken.add(id);
            }
        });
        return broken;
    }

    /** The slowest tests by average time over the runs in which they ran, slowest first. */
    public List<Map.Entry<String, Double>> slowest(int limit) {
        Map<String, List<Double>> times = new LinkedHashMap<>();
        for (Run run : runs) {
            for (TestResult result : run.results()) {
                if (result.outcome() != Outcome.SKIPPED) {
                    times.computeIfAbsent(result.id(), id -> new ArrayList<>()).add(result.seconds());
                }
            }
        }
        return times.entrySet().stream()
                .map(entry -> Map.entry(entry.getKey(),
                        entry.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0)))
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .toList();
    }

    private static Run parse(String name, InputStream in) throws IOException {
        try {
            Document document = secureBuilder().parse(in);
            Element root = document.getDocumentElement();
            List<TestResult> results = new ArrayList<>();
            NodeList cases = document.getElementsByTagName("testcase");
            for (int i = 0; i < cases.getLength(); i++) {
                Element testCase = (Element) cases.item(i);
                String id = testCase.getAttribute("classname") + "." + testCase.getAttribute("name");
                double seconds = testCase.getAttribute("time").isEmpty() ? 0 : Double.parseDouble(testCase.getAttribute("time"));
                Element failure = first(testCase, "failure");
                Element error = first(testCase, "error");
                Element skipped = first(testCase, "skipped");
                if (failure != null || error != null) {
                    Element problem = failure != null ? failure : error;
                    results.add(new TestResult(id, Outcome.FAILED, seconds, problem.getAttribute("message")));
                } else if (skipped != null) {
                    results.add(new TestResult(id, Outcome.SKIPPED, seconds, skipped.getAttribute("message")));
                } else {
                    results.add(new TestResult(id, Outcome.PASSED, seconds, ""));
                }
            }
            return new Run(name, root.getAttribute("timestamp"), results);
        } catch (ParserConfigurationException | SAXException e) {
            throw new IOException("Not a JUnit XML file: " + name, e);
        }
    }

    private static Element first(Element parent, String tag) {
        NodeList found = parent.getElementsByTagName(tag);
        return found.getLength() == 0 ? null : (Element) found.item(0);
    }

    /** Result files can come from anywhere, so external entities and DTDs are switched off (no XXE). */
    private static DocumentBuilder secureBuilder() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setExpandEntityReferences(false);
        return factory.newDocumentBuilder();
    }
}
