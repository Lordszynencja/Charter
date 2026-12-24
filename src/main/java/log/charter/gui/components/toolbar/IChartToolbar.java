package log.charter.gui.components.toolbar;

import log.charter.services.editModes.EditMode;

public interface IChartToolbar {
	public void updateValues();

	public void updateTypingPartValue(EditMode editMode);

	public void focusGrid();
}
