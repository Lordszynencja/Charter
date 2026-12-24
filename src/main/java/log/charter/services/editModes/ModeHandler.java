package log.charter.services.editModes;

import log.charter.gui.ChartPanel;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseButtonPressReleaseHandler.MouseButtonPressReleaseData;

public interface ModeHandler {
	public void rightClick(ChartPanel chartPanel, MouseButtonPressReleaseData clickData);

	public void changeLength(EditPlace editPlace, int change);

	public void handleNumber(ChartPanel chartPanel, int number);

	public void clearNumbers();
}
