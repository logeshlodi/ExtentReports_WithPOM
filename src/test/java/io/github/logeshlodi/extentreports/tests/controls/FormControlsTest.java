package io.github.logeshlodi.extentreports.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.extentreports.pages.controls.HorizontalSliderPage;
import io.github.logeshlodi.extentreports.pages.controls.SelectMenuPage;
import io.github.logeshlodi.extentreports.pages.controls.SeleniumFormPage;
import io.github.logeshlodi.extentreports.pages.controls.TooltipPage;
import io.github.logeshlodi.extentreports.pages.controls.WebFormPage;
import io.github.logeshlodi.extentreports.tests.BaseTest;

/**
 * Every common form control, through the page objects in {@code pages.controls}. Each page object
 * writes its steps into the Extent entry, and a screenshot with each result ({@code ControlsPage}).
 *
 * <p>Dec 2026 (coverage round): new. Live pages: Selenium's web form and form page, jQuery UI's
 * selectmenu and tooltip demos, the-internet's horizontal slider; {@code -Dsite=local} for the copies.
 */
public class FormControlsTest extends BaseTest {

    @Test(groups = {"local", "live"}, description = "Text field, password, text area, disabled and read-only fields, submit")
    public void textFieldsAndSubmit() {
        WebFormPage form = new WebFormPage(getDriver()).open().typeText("Selenium").typeText(" with Extent");
        assertThat(form.textValue()).isEqualTo("Selenium with Extent");
        form.fillPasswordAndTextArea("Not-a-real-password-1", "first line\nsecond line");
        assertThat(form.textAreaValue()).isEqualTo("first line\nsecond line");
        form.verifyDisabledAndReadOnlyFields().submitAndVerifyReceived();
    }

    @Test(groups = {"local", "live"}, description = "A <select>: by visible text and by value")
    public void singleSelect() {
        SeleniumFormPage page = new SeleniumFormPage(getDriver()).open();
        assertThat(page.numberOptionCount()).isEqualTo(4);
        assertThat(page.selectNumber("Four").selectedNumber()).isEqualTo("Four");
        assertThat(page.selectNumberByValue("two").selectedNumber()).isEqualTo("Two");
    }

    @Test(groups = {"local", "live"}, description = "A multi-select: clear it and choose two")
    public void multiSelect() {
        SeleniumFormPage page = new SeleniumFormPage(getDriver()).open();
        assertThat(page.selectedBreakfast()).containsExactly("Eggs", "Sausages");
        assertThat(page.chooseBreakfast("Ham", "Onion gravy").selectedBreakfast()).containsExactly("Ham", "Onion gravy");
    }

    @Test(groups = {"local", "live"}, description = "A custom drop-down drawn over a hidden <select>")
    public void customDropdown() {
        SelectMenuPage page = new SelectMenuPage(getDriver()).open();
        assertThat(page.shownSpeed()).isEqualTo("Medium");
        assertThat(page.chooseSpeed("Fast").shownSpeed()).isEqualTo("Fast");
        assertThat(page.hiddenSelectValue()).isEqualTo("Fast");
    }

    @Test(groups = {"local", "live"}, description = "Check boxes and radio buttons")
    public void checkboxesAndRadios() {
        SeleniumFormPage page = new SeleniumFormPage(getDriver()).open();
        assertThat(page.isChecked("checky")).isFalse();
        assertThat(page.toggleCheckbox("checky").isChecked("checky")).isTrue();
        assertThat(page.toggleCheckbox("checkedchecky").isChecked("checkedchecky")).isFalse();
        assertThat(page.isEnabled("disabledchecky")).isFalse();

        assertThat(page.chosenSnack()).isEqualTo("cheese and peas");
        assertThat(page.chooseSnack("peas").chosenSnack()).isEqualTo("peas");
    }

    @Test(groups = {"local", "live"}, description = "A text area, and select all to replace its text")
    public void textArea() {
        SeleniumFormPage page = new SeleniumFormPage(getDriver()).open().typeIntoEmptyTextArea("Line one\nLine two");
        assertThat(page.textAreaValue()).isEqualTo("Line one\nLine two");
        assertThat(page.replaceTextAreaText("final text").textAreaValue()).isEqualTo("final text");
    }

    @Test(groups = {"local", "live"}, description = "A slider set with the keyboard")
    public void slider() {
        HorizontalSliderPage page = new HorizontalSliderPage(getDriver()).open();
        assertThat(page.moveFromStart(3)).isEqualTo("1.5");
        assertThat(page.moveToEnd()).isEqualTo("5");
    }

    @Test(groups = {"local", "live"}, description = "A title attribute and a tooltip the page draws on hover")
    public void tooltip() {
        TooltipPage page = new TooltipPage(getDriver()).open();
        String text = "We ask for your age only for statistical purposes.";
        assertThat(page.ageTitle()).isEqualTo(text);
        assertThat(page.hoverAgeAndReadTooltip()).isEqualTo(text);
    }
}
