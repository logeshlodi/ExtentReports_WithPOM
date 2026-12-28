package io.github.logeshlodi.extentreports.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.extentreports.pages.controls.EntryAdPage;
import io.github.logeshlodi.extentreports.pages.controls.FramesPage;
import io.github.logeshlodi.extentreports.pages.controls.JavaScriptAlertsPage;
import io.github.logeshlodi.extentreports.pages.controls.MultipleWindowsPage;
import io.github.logeshlodi.extentreports.pages.controls.ShadowRootPage;
import io.github.logeshlodi.extentreports.tests.BaseTest;

/**
 * Browser dialogs, a modal window, frames, windows and tabs, and shadow DOM, through page objects
 * that log every step to Extent.
 *
 * <p>Dec 2026 (coverage round): new. Live pages: the-internet (alerts, entry ad, nested frames,
 * windows) and Selenium's test pages (iframes, shadow root); {@code -Dsite=local} for the copies.
 */
public class DialogsFramesWindowsTest extends BaseTest {

    @Test(groups = {"local", "live"}, description = "Accept an alert, dismiss a confirm, answer a prompt")
    public void alertConfirmPrompt() {
        JavaScriptAlertsPage page = new JavaScriptAlertsPage(getDriver()).open();
        assertThat(page.acceptAlert()).isEqualTo("I am a JS Alert");
        assertThat(page.result()).isEqualTo("You successfully clicked an alert");
        assertThat(page.dismissConfirm().result()).isEqualTo("You clicked: Cancel");
        assertThat(page.answerPrompt("Extent").result()).isEqualTo("You entered: Extent");
    }

    @Test(groups = {"local", "live"}, description = "Close a modal window that is part of the page")
    public void modalWindow() {
        EntryAdPage page = new EntryAdPage(getDriver()).open();
        assertThat(page.modalTitle()).isEqualToIgnoringCase("This is a modal window");
        assertThat(page.closeModal().isModalShown()).isFalse();
    }

    @Test(groups = {"local", "live"}, description = "Nested frames: by name, two levels down")
    public void nestedFrames() {
        FramesPage page = new FramesPage(getDriver()).openNestedFrames();
        assertThat(page.textInFrame("frame-top", "frame-left")).isEqualTo("LEFT");
        assertThat(page.textInFrame("frame-top", "frame-middle")).isEqualTo("MIDDLE");
        assertThat(page.textInFrame("frame-top", "frame-right")).isEqualTo("RIGHT");
        assertThat(page.textInFrame("frame-bottom")).isEqualTo("BOTTOM");
    }

    @Test(groups = {"local", "live"}, description = "Fill and send a form inside an iframe")
    public void formInsideAnIframe() {
        FramesPage page = new FramesPage(getDriver()).openIframes();
        assertThat(page.sendFormInsideIframe("learner@example.com", "30")).isEqualTo("We Arrive Here");
        assertThat(page.topPageHeading()).isEqualTo("This is the heading");
    }

    @Test(groups = {"local", "live"}, description = "A tab opened by a link, and a tab opened by Selenium")
    public void windowsAndTabs() {
        MultipleWindowsPage page = new MultipleWindowsPage(getDriver()).open();
        assertThat(page.headingInNewTab()).isEqualTo("New Window");
        assertThat(page.openTablesInNewTab()).isEqualTo(2);
    }

    @Test(groups = {"local", "live"}, description = "A check box inside a shadow root")
    public void shadowDom() {
        ShadowRootPage page = new ShadowRootPage(getDriver()).open();
        assertThat(page.normalSearchFindsTheCheckbox()).isFalse();
        assertThat(page.tickShadowCheckbox().isShadowCheckboxTicked()).isTrue();
    }
}
