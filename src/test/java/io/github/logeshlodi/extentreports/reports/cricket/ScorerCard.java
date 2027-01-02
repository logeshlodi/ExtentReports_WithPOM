package io.github.logeshlodi.extentreports.reports.cricket;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Reads a batting card from a CSV file: one line per batter with runs, balls and the strike rate
 * written on the card. Two files use it:
 * <ul>
 *   <li>{@code src/test/resources/cricket/batting-card.csv}: the correct card, test data for
 *       {@link StrikeRateTest};</li>
 *   <li>{@code src/test/resources/cricket/scorer-card.csv}: the card a scorer wrote by hand, with one
 *       mistake in it, which {@link CricketTestRun} finds and reports.</li>
 * </ul>
 */
public final class ScorerCard {

    /** One batter's line, with the strike rate exactly as written on the card. */
    public record Line(String batter, int runs, int balls, String strikeRate) {
    }

    private ScorerCard() {
    }

    public static List<Line> read(Path csvFile) throws IOException {
        return Files.readAllLines(csvFile).stream()
                .skip(1) // the heading line: batter,runs,balls,strikeRate
                .filter(line -> !line.isBlank())
                .map(line -> line.split(","))
                .map(cells -> new Line(cells[0].trim(), Integer.parseInt(cells[1].trim()),
                        Integer.parseInt(cells[2].trim()), cells[3].trim()))
                .toList();
    }
}
