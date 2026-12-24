package log.charter.gui.menuHandlers;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JMenu;
import javax.swing.JMenuItem;

import log.charter.data.ChartData;
import log.charter.data.config.Localization.Label;
import log.charter.data.song.Arrangement;
import log.charter.data.song.vocals.VocalPath;
import log.charter.gui.ChartPanel;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.editModes.ModeManager;

public class SecondViewMenuHandler extends CharterMenuHandler {
	private static ChartPanel secondViewChartPanel;

	public static void setSecondViewChartPanel(final ChartPanel newSecondViewChartPanel) {
		if (newSecondViewChartPanel == null) {
			throw new IllegalArgumentException("Can't set second view to null!");
		}
		if (secondViewChartPanel != null) {
			throw new IllegalArgumentException("Second view is already set!");
		}

		SecondViewMenuHandler.secondViewChartPanel = newSecondViewChartPanel;
	}

	private static EditPlace getEditPlaceSafe() {
		if (secondViewChartPanel == null) {
			return new EditPlace();
		}

		return secondViewChartPanel.editPlace();
	}

	private ChartData chartData;
	private ModeManager modeManager;

	@Override
	boolean isApplicable() {
		return modeManager.getMode() != EditMode.EMPTY;
	}

	private String getNameWithSelect(final String name, final boolean isSelected) {
		if (isSelected) {
			return "> " + name;
		}

		return name;
	}

	private String getNameWithSelect(final Label label, final boolean isSelected) {
		return getNameWithSelect(label.label(), isSelected);
	}

	private void addVocalPathsList(final JMenu menu, final EditPlace editPlace) {
		for (int i = 0; i < chartData.songChart.vocalPaths.size(); i++) {
			final VocalPath vocalPath = chartData.songChart.vocalPaths.get(i);
			final boolean vocalsSelected = i == editPlace.vocalsId && editPlace.editMode == EditMode.VOCALS;
			final int vocalPathId = i;

			final String vocalsLabel = getNameWithSelect(vocalPath.getName(vocalPathId), vocalsSelected);

			final JMenuItem menuItem = createItem(vocalsLabel,
					() -> secondViewChartPanel.editPlace(editPlace.editMode(EditMode.VOCALS).vocalsId(vocalPathId)));
			if (vocalPath.color != null) {
				menuItem.setForeground(vocalPath.color);
			}
			menuItem.setFont(menuItem.getFont().deriveFont(Font.BOLD));
			menu.add(menuItem);
		}
	}

	private Color getArrangementLabelColor(final Arrangement arrangement) {
		Color color = switch (arrangement.arrangementType) {
			case Lead -> new Color(255, 200, 80);
			case Rhythm -> new Color(120, 255, 120);
			case Bass -> new Color(80, 120, 255);
			default -> new Color(255, 255, 120);
		};

		if (arrangement.forceExport) {
			color = switch (arrangement.arrangementType) {
				case Lead -> new Color(255, 255, 0);
				case Rhythm -> new Color(0, 255, 0);
				case Bass -> new Color(0, 0, 255);
				default -> new Color(255, 255, 255);
			};
		} else if (arrangement.ignore) {
			color = color.darker().darker();
		}

		return color;
	}

	private void addArrangementsList(final JMenu menu, final EditPlace editPlace) {
		for (int i = 0; i < chartData.songChart.arrangements.size(); i++) {
			final Arrangement arrangement = chartData.songChart.arrangements.get(i);
			final boolean arrangementSelected = i == editPlace.arrangementId && editPlace.editMode == EditMode.GUITAR;
			final String arrangementLabel = getNameWithSelect(arrangement.getTypeNameLabel(i), arrangementSelected);
			final int arrangementId = i;

			final JMenuItem menuItem = createItem(arrangementLabel, () -> secondViewChartPanel
					.editPlace(editPlace.editMode(EditMode.GUITAR).arrangementId(arrangementId).levelId(0)));
			menuItem.setForeground(getArrangementLabelColor(arrangement));
			menuItem.setFont(menuItem.getFont().deriveFont(Font.BOLD));
			menu.add(menuItem);
		}
	}

	private void createLevelMenuItems(final JMenu menu, final EditPlace editPlace) {
		for (int level = 0; level < chartData.arrangement().levels.size(); level++) {
			final String levelLabel = getNameWithSelect("Level " + level, level == chartData.currentLevel);
			final int levelToChangeTo = level;
			menu.add(createItem(levelLabel, () -> secondViewChartPanel.editPlace(editPlace.levelId(levelToChangeTo))));
		}
	}

	@Override
	JMenu prepareMenu() {
		final EditPlace editPlace = getEditPlaceSafe();

		final JMenu menu = createMenu(Label.SECOND_VIEW);

		final String tempoMapLabel = getNameWithSelect(Label.ARRANGEMENT_MENU_TEMPO_MAP,
				editPlace.editMode == EditMode.TEMPO_MAP);
		menu.add(createItem(tempoMapLabel,
				() -> secondViewChartPanel.editPlace(editPlace.editMode(EditMode.TEMPO_MAP))));

		menu.addSeparator();
		final String showlightsLabel = getNameWithSelect(Label.ARRANGEMENT_MENU_SHOWLIGHTS,
				editPlace.editMode == EditMode.SHOWLIGHTS);
		menu.add(createItem(showlightsLabel,
				() -> secondViewChartPanel.editPlace(editPlace.editMode(EditMode.SHOWLIGHTS))));

		menu.addSeparator();
		addVocalPathsList(menu, editPlace);

		menu.addSeparator();
		addArrangementsList(menu, editPlace);

		if (editPlace.editMode == EditMode.GUITAR) {
			menu.addSeparator();
			createLevelMenuItems(menu, editPlace);
		}

		return menu;
	}
}
