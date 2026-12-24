package log.charter.gui.menuHandlers;

import static java.util.Arrays.asList;
import static log.charter.data.config.GraphicalConfig.inputSize;

import java.awt.Dimension;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JMenu;
import javax.swing.JMenuBar;

import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.gui.ChartPanel;
import log.charter.gui.CharterFrame;
import log.charter.services.CharterContext;
import log.charter.services.CharterContext.Initiable;

public class CharterMenuBar extends JMenuBar implements Initiable {
	private static final long serialVersionUID = -5784270027920161709L;

	public static final ColorLabel backgroundColor = ColorLabel.BASE_BG_2;

	private CharterContext charterContext;
	private CharterFrame charterFrame;

	private final ArrangementMenuHandler arrangementMenuHandler = new ArrangementMenuHandler();
	private final EditMenuHandler editMenuHandler = new EditMenuHandler();
	private final FileMenuHandler fileMenuHandler = new FileMenuHandler();
	private final GuitarMenuHandler guitarMenuHandler = new GuitarMenuHandler();
	private final InfoMenuHandler infoMenuHandler = new InfoMenuHandler();
	private final ItemsMenuHandler itemsMenuHandler = new ItemsMenuHandler();
	private final MusicMenuHandler musicMenuHandler = new MusicMenuHandler();
	private final SecondViewMenuHandler secondViewMenuHandler = new SecondViewMenuHandler();
	private final TempoMapMenuHandler tempoMapMenuHandler = new TempoMapMenuHandler();
	private final VocalsMenuHandler vocalsMenuHandler = new VocalsMenuHandler();

	private final List<CharterMenuHandler> menusOrder = asList(//
			fileMenuHandler, //
			editMenuHandler, //
			musicMenuHandler, //
			arrangementMenuHandler, //
			secondViewMenuHandler, //
			vocalsMenuHandler, //
			itemsMenuHandler, //
			guitarMenuHandler, //
			tempoMapMenuHandler, //
			infoMenuHandler);

	@Override
	public void init() {
		charterContext.initObject(arrangementMenuHandler);
		charterContext.initObject(editMenuHandler);
		charterContext.initObject(fileMenuHandler);
		charterContext.initObject(guitarMenuHandler);
		charterContext.initObject(infoMenuHandler);
		charterContext.initObject(itemsMenuHandler);
		charterContext.initObject(musicMenuHandler);
		charterContext.initObject(secondViewMenuHandler);
		charterContext.initObject(tempoMapMenuHandler);
		charterContext.initObject(vocalsMenuHandler);

		setBackground(backgroundColor.color());

		refreshMenus();

		charterFrame.setJMenuBar(this);
	}

	public void refreshMenus() {
		final Dimension size = new Dimension(1, inputSize);
		setMinimumSize(size);
		setSize(size);
		setMaximumSize(size);
		setPreferredSize(size);

		final List<JMenu> menusToAdd = menusOrder.stream()//
				.filter(menu -> menu.isApplicable())//
				.map(menu -> menu.prepareMenu())//
				.collect(Collectors.toList());

		removeAll();
		menusToAdd.forEach(this::add);
		validate();

		ChartPanel.additionalPanels.forEach(ChartPanel::refreshMenu);
	}
}
