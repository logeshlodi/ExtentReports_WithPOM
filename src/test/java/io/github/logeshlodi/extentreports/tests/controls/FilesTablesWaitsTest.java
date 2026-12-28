package io.github.logeshlodi.extentreports.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.testng.annotations.Test;

import io.github.logeshlodi.extentreports.pages.controls.DatePickerPage;
import io.github.logeshlodi.extentreports.pages.controls.DynamicControlsPage;
import io.github.logeshlodi.extentreports.pages.controls.FilesPage;
import io.github.logeshlodi.extentreports.pages.controls.TablesPage;
import io.github.logeshlodi.extentreports.tests.BaseTest;

/**
 * File upload and download, a date picker, static and paginated tables, and elements that
 * disappear, come back or become enabled.
 *
 * <p>Dec 2026 (coverage round): new. Live pages: Selenium's upload and download pages, jQuery UI's
 * date picker, the-internet (tables, dynamic controls), LetCode's advanced table;
 * {@code -Dsite=local} for the copies.
 */
public class FilesTablesWaitsTest extends BaseTest {

    @Test(groups = {"local", "live"}, description = "Choose two files to upload (nothing is sent)")
    public void upload() throws IOException {
        Path folder = Files.createTempDirectory("upload-");
        Path first = Files.writeString(folder.resolve("first.txt"), "first file");
        Path second = Files.writeString(folder.resolve("second.txt"), "second file");
        assertThat(new FilesPage(getDriver()).openUpload().chooseFiles(first, second)).containsExactly("first.txt", "second.txt");
    }

    @Test(groups = {"local", "live"}, description = "Download a file and check it")
    public void download() throws IOException, InterruptedException {
        Path folder = Files.createTempDirectory("download-");
        assertThat(new FilesPage(getDriver()).openDownloads().downloadFirstFile(folder)).isNotBlank();
    }

    @Test(groups = {"local", "live"}, description = "Pick a day in a date picker")
    public void datePicker() {
        assertThat(new DatePickerPage(getDriver()).open().pickDay("11")).matches("\\d{2}/11/\\d{4}");
    }

    @Test(groups = {"local", "live"}, description = "A static table: rows, a column, a cell found from its row")
    public void staticTable() {
        TablesPage page = new TablesPage(getDriver()).openStaticTable();
        assertThat(page.staticRowCount()).isEqualTo(4);
        assertThat(page.lastNames()).contains("Smith", "Bach", "Doe", "Conway");
        assertThat(page.dueFor("Bach")).isEqualTo("$51.00");
    }

    @Test(groups = {"local", "live"}, description = "A paginated table: every page, page size and search")
    public void paginatedTable() {
        TablesPage page = new TablesPage(getDriver()).openPaginatedTable();
        assertThat(page.numbersOnEveryPage()).hasSizeGreaterThan(10).startsWith(1, 2, 3, 4, 5, 6).doesNotHaveDuplicates().isSorted();
        assertThat(page.showEntries(10).rowCount()).isEqualTo(10);
        assertThat(page.search("Aberdeen").column(2)).containsExactly("University of Aberdeen");
    }

    @Test(groups = {"local", "live"}, description = "A paginated table sorted by clicking a header")
    public void sortTable() {
        List<String> names = new TablesPage(getDriver()).openPaginatedTable().sortByUniversityName().column(2);
        List<String> ascending = names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
        assertThat(names).satisfiesAnyOf(
                sorted -> assertThat(sorted).isEqualTo(ascending),
                sorted -> assertThat(sorted).isEqualTo(ascending.reversed()));
    }

    @Test(groups = {"local", "live"}, description = "A check box disappears and comes back; a field becomes enabled")
    public void dynamicControls() {
        DynamicControlsPage page = new DynamicControlsPage(getDriver()).open();
        assertThat(page.removeCheckbox()).isEqualTo("It's gone!");
        assertThat(page.addCheckbox()).isEqualTo("It's back!");
        assertThat(page.isInputEnabled()).isFalse();
        assertThat(page.enableAndType("now I can type").inputValue()).isEqualTo("now I can type");
    }
}
