package log.charter.gui;

import static log.charter.gui.chartPanelDrawers.common.DrawerUtils.constants;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

import log.charter.data.ChartData;
import log.charter.data.config.GraphicalConfig;
import log.charter.data.config.Localization.Label;
import log.charter.data.song.Arrangement;
import log.charter.data.song.vocals.VocalPath;
import log.charter.gui.chartPanelDrawers.ArrangementDrawer;
import log.charter.gui.chartPanelDrawers.common.BackgroundDrawer;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.gui.chartPanelDrawers.common.MarkerDrawer;
import log.charter.gui.components.tabs.HelpTab;
import log.charter.gui.components.utils.ComponentUtils;
import log.charter.gui.menuHandlers.CharterMenuBar;
import log.charter.gui.menuHandlers.SecondViewMenuHandler;
import log.charter.io.Logger;
import log.charter.services.CharterContext;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.mouseAndKeyboard.ChartPanelMouseHandler;
import log.charter.services.mouseAndKeyboard.KeyboardHandler;

public class ChartPanel extends JComponent implements Initiable {
	private static final long serialVersionUID = -3439446235287039031L;

	public static final List<ChartPanel> additionalPanels = new ArrayList<>();

	private final boolean mainPanel;

	public final ChartPanelMouseHandler mouseHandler = new ChartPanelMouseHandler(this);

	private ArrangementDrawer arrangementDrawer;
	private BackgroundDrawer backgroundDrawer;
	private ChartData chartData;
	private CharterContext charterContext;
	private CharterMenuBar charterMenuBar;
	private ChartTimeHandler chartTimeHandler;
	private HelpTab helpTab;
	private KeyboardHandler keyboardHandler;
	private MarkerDrawer markerDrawer;

	private EditPlace editPlace = new EditPlace(EditMode.GUITAR, 0, 0, 0);

	public ChartPanel(final boolean mainPanel) {
		super();

		this.mainPanel = mainPanel;
		if (!mainPanel) {
			additionalPanels.add(this);
			if (additionalPanels.size() == 1) {
				SecondViewMenuHandler.setSecondViewChartPanel(this);
			}
		}
	}

	@Override
	public void init() {
		charterContext.initObject(mouseHandler);

		setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
		setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);

		addMouseListener(mouseHandler);
		addMouseMotionListener(mouseHandler);
		addMouseWheelListener(mouseHandler);
		addKeyListener(keyboardHandler);

		setDoubleBuffered(false);
		setFocusable(true);
		setFocusTraversalKeysEnabled(false);

		final DrawerConstants constants = constants(chartData, editPlace);
		setSize(getWidth(), constants.editAreaHeight);
	}

	private void setNewPlace(final EditPlace newEditPlace) {
		editPlace = newEditPlace;
		refreshMenu();
	}

	protected JMenuItem createItem(final String label, final Runnable onAction) {
		final JMenuItem menuItem = new JMenuItem(label);
		menuItem.addActionListener(e -> {
			try {
				onAction.run();
			} catch (final Throwable t) {
				Logger.error("Couldn't do action " + label, t);
				ComponentUtils.showPopup(this, Label.ERROR, t.getLocalizedMessage());
			}
		});
		menuItem.setBackground(CharterMenuBar.backgroundColor.color());
		menuItem.setFont(menuItem.getFont().deriveFont(GraphicalConfig.inputSize / 1.6f));

		return menuItem;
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

	private void addVocalPathsList(final JPopupMenu menu) {
		for (int i = 0; i < chartData.songChart.vocalPaths.size(); i++) {
			final VocalPath vocalPath = chartData.songChart.vocalPaths.get(i);
			final boolean vocalsSelected = i == editPlace.vocalsId && editPlace.editMode == EditMode.VOCALS;
			final int vocalPathId = i;

			final String vocalsLabel = getNameWithSelect(vocalPath.getName(vocalPathId), vocalsSelected);

			final JMenuItem menuItem = createItem(vocalsLabel,
					() -> setNewPlace(editPlace.editMode(EditMode.VOCALS).vocalsId(vocalPathId)));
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

	private void addArrangementsList(final JPopupMenu menu) {
		for (int i = 0; i < chartData.songChart.arrangements.size(); i++) {
			final Arrangement arrangement = chartData.songChart.arrangements.get(i);
			final boolean arrangementSelected = i == editPlace.arrangementId && editPlace.editMode == EditMode.GUITAR;
			final String arrangementLabel = getNameWithSelect(arrangement.getTypeNameLabel(i), arrangementSelected);
			final int arrangementId = i;

			final JMenuItem menuItem = createItem(arrangementLabel,
					() -> setNewPlace(editPlace.editMode(EditMode.GUITAR).arrangementId(arrangementId).levelId(0)));
			menuItem.setForeground(getArrangementLabelColor(arrangement));
			menuItem.setFont(menuItem.getFont().deriveFont(Font.BOLD));
			menu.add(menuItem);
		}
	}

	private void createLevelMenuItems(final JPopupMenu menu) {
		for (int level = 0; level < chartData.arrangement().levels.size(); level++) {
			final String levelLabel = getNameWithSelect("Level " + level, level == chartData.currentLevel);
			final int levelToChangeTo = level;
			menu.add(createItem(levelLabel, () -> setNewPlace(editPlace.levelId(levelToChangeTo))));
		}
	}

	private JPopupMenu preparePopupMenu() {
		final JPopupMenu menu = new JPopupMenu();

		final String tempoMapLabel = getNameWithSelect(Label.ARRANGEMENT_MENU_TEMPO_MAP,
				editPlace.editMode == EditMode.TEMPO_MAP);
		menu.add(createItem(tempoMapLabel, () -> setNewPlace(editPlace.editMode(EditMode.TEMPO_MAP))));

		menu.addSeparator();
		final String showlightsLabel = getNameWithSelect(Label.ARRANGEMENT_MENU_SHOWLIGHTS,
				editPlace.editMode == EditMode.SHOWLIGHTS);
		menu.add(createItem(showlightsLabel, () -> setNewPlace(editPlace.editMode(EditMode.SHOWLIGHTS))));

		menu.addSeparator();
		addVocalPathsList(menu);

		menu.addSeparator();
		addArrangementsList(menu);

		if (editPlace.editMode == EditMode.GUITAR) {
			menu.addSeparator();
			createLevelMenuItems(menu);
		}

		return menu;
	}

	public EditPlace editPlace() {
		if (!mainPanel) {
			return editPlace;
		}

		return chartData.defaultEditPlace();
	}

	public void editPlace(final EditPlace newEditPlace) {
		if (newEditPlace == null) {
			throw new IllegalArgumentException("Can't set edit place to null!");
		}

		editPlace = newEditPlace;
		charterMenuBar.refreshMenus();
	}

	private void paintComponent2D(final Graphics2D g) {
		final double time = chartTimeHandler.time();
		backgroundDrawer.draw(this, g, time);

		if (chartData.isEmpty) {
			return;
		}

		arrangementDrawer.draw(this, g, time);
		markerDrawer.draw(editPlace(), g, time);

		if (mainPanel) {
			helpTab.addFrameTime("2D editor");
		}
	}

	@Override
	public void paintComponent(final Graphics g) {
		if (g instanceof Graphics2D) {
			paintComponent2D((Graphics2D) g);
		}
	}

	public void refreshMenu() {
		this.add(preparePopupMenu());
	}
}
