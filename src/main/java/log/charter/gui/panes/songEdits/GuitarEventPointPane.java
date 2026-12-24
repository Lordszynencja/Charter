package log.charter.gui.panes.songEdits;

import static log.charter.data.config.GraphicalConfig.inputSize;
import static log.charter.gui.components.utils.ComponentUtils.defaultTextInputFontSize;
import static log.charter.gui.components.utils.ComponentUtils.setDefaultFontSize;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;

import log.charter.data.ChartData;
import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.data.config.Localization.Label;
import log.charter.data.song.Arrangement;
import log.charter.data.song.EventPoint;
import log.charter.data.song.EventType;
import log.charter.data.song.Phrase;
import log.charter.data.song.SectionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.containers.CharterScrollPane;
import log.charter.gui.components.containers.ParamsPane;
import log.charter.gui.components.simple.AutocompleteInput;
import log.charter.gui.components.simple.CharterSelect;
import log.charter.gui.components.simple.CharterSelect.ItemHolder;
import log.charter.gui.components.utils.validators.IntValueValidator;
import log.charter.services.editModes.EditMode.EditPlace;

public class GuitarEventPointPane extends ParamsPane {
	private static final long serialVersionUID = -4754359602173894487L;

	private final ChartData data;
	private final UndoSystem undoSystem;
	private final EditPlace editPlace;

	private AutocompleteInput<String> phraseNameInput;
	private JLabel phraseHint;
	private JTextField phraseLevelInput;
	private JCheckBox phraseSoloInput;
	private JTable eventsTable;

	private final EventPoint eventPoint;

	private SectionType section;
	private int phraseLevel;
	private boolean phraseSolo;
	private final List<EventType> events;

	public GuitarEventPointPane(final ChartData data, final CharterFrame frame, final UndoSystem undoSystem,
			final EditPlace editPlace, final EventPoint eventPoint, final Runnable onCancel) {
		super(frame, Label.GUITAR_EVENT_POINT_PANE, inputSize * 20);
		this.data = data;
		this.undoSystem = undoSystem;
		this.editPlace = editPlace;

		this.eventPoint = eventPoint;

		final Arrangement arrangement = data.arrangement(editPlace);

		section = eventPoint.section;
		final Phrase phrase = arrangement.phrases.get(eventPoint.phrase);
		if (phrase != null) {
			phraseLevel = phrase.maxDifficulty;
			phraseSolo = phrase.solo;
		}
		events = new ArrayList<>(eventPoint.events);

		final AtomicInteger row = new AtomicInteger(0);
		prepareSectionInput(row);
		preparePhraseInputs(row, eventPoint.phrase == null ? "" : eventPoint.phrase);
		prepareEventList(row);

		setOnFinish(this::saveAndExit, onCancel);
		addDefaultFinish(row.incrementAndGet());
	}

	private void onSectionChange(final SectionType newSection) {
		section = newSection;

		phraseHint.setText(section == null ? "" : section.label.label());
		phraseHint.setVisible(!phraseHint.getText().isBlank() && phraseNameInput.getText().isBlank());
		phraseHint.repaint();
	}

	private void prepareSectionInput(final AtomicInteger row) {
		final List<SectionType> sectionTypes = new ArrayList<>();
		sectionTypes.add(null);
		for (final SectionType sectionType : SectionType.values()) {
			sectionTypes.add(sectionType);
		}

		final CharterSelect<SectionType> input = new CharterSelect<>(sectionTypes, section,
				v -> v == null ? "" : v.label.label(), this::onSectionChange);
		setDefaultFontSize(input);

		addLabel(row.get(), inputSize, Label.SECTION_TYPE, 0);
		this.add(input, inputSize * 5, getY(row.getAndIncrement()), inputSize * 10, inputSize);
	}

	private void preparePhraseInputs(final AtomicInteger row, final String phrase) {
		addLabel(row.get(), inputSize, Label.PHRASE_NAME, 0);

		phraseHint = new JLabel(section == null ? "" : section.label.label());
		phraseHint.setVisible(false);
		phraseHint.setForeground(ColorLabel.BASE_DARK_TEXT.color());
		phraseHint.setCursor(new Cursor(Cursor.TEXT_CURSOR));
		phraseHint.setFont(phraseHint.getFont().deriveFont(defaultTextInputFontSize()));
		this.add(phraseHint, inputSize * 5 + 2, getY(row.get()) - 2, inputSize * 5, inputSize);

		phraseNameInput = new AutocompleteInput<>(this, inputSize * 5, phrase, this::getPossiblePhraseNames, s -> s,
				this::onPhraseNameSelected);
		setDefaultFontSize(phraseNameInput);
		this.add(phraseNameInput, inputSize * 5, getY(row.getAndIncrement()) - 2, inputSize * 5, inputSize);

		phraseNameInput.addFocusListener(new FocusListener() {
			@Override
			public void focusLost(final FocusEvent e) {
				phraseHint.setVisible(!phraseHint.getText().isBlank() && phraseNameInput.getText().isBlank());
			}

			@Override
			public void focusGained(final FocusEvent e) {
				phraseHint.setVisible(false);
			}
		});

		addIntConfigValue(row.get(), inputSize * 5 / 2, inputSize * 5 / 2, Label.LEVEL, phraseLevel, inputSize * 3 / 2, //
				new IntValueValidator(0, data.arrangement(editPlace).levels.size()), v -> phraseLevel = v, false);
		phraseLevelInput = (JTextField) getPart(-1);

		addConfigCheckbox(row.getAndIncrement(), inputSize * 15 / 2, 0, Label.GUITAR_BEAT_PANE_PHRASE_SOLO, phraseSolo,
				val -> phraseSolo = val);
		phraseSoloInput = (JCheckBox) getPart(-1);
	}

	private List<String> getPossiblePhraseNames(final String text) {
		final String query = text.toLowerCase();

		final List<String> phraseNames = data.phrases(editPlace).keySet().stream()//
				.filter(phraseName -> !phraseName.equals("COUNT") && !phraseName.equals("END")
						&& phraseName.toLowerCase().contains(query))//
				.collect(Collectors.toCollection(ArrayList::new));

		if ("count".contains(query)) {
			phraseNames.add("COUNT");
		}
		if ("end".contains(query)) {
			phraseNames.add("END");
		}
		phraseNames.sort(null);

		return phraseNames;
	}

	private void onPhraseNameSelected(final String phraseName) {
		phraseNameInput.setTextWithoutUpdate(phraseName);

		Phrase phrase = data.phrases(editPlace).get(phraseName);
		if (phrase == null) {
			phrase = new Phrase();
		}
		phraseLevel = phrase.maxDifficulty;
		phraseSolo = phrase.solo;

		phraseLevelInput.setText(phraseLevel + "");
		phraseSoloInput.setSelected(phraseSolo);
	}

	private void prepareEventList(final AtomicInteger row) {
		final List<EventType> eventTypes = new ArrayList<>();
		eventTypes.add(null);
		for (final EventType type : EventType.values()) {
			eventTypes.add(type);
		}

		final CharterSelect<EventType> input = new CharterSelect<>(eventTypes, null, e -> e == null ? "" : e.label,
				null);
		setDefaultFontSize(input);
		input.setMinimumSize(new Dimension(inputSize * 5, inputSize));

		final DefaultTableModel tableModel = new DefaultTableModel();
		tableModel.setRowCount(events.size());
		tableModel.setColumnCount(1);
		eventsTable = new JTable(tableModel);
		eventsTable.setShowGrid(false);
		eventsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		eventsTable.setRowHeight(inputSize);
		eventsTable.setTableHeader(new JTableHeader());

		final TableColumn column = eventsTable.getColumnModel().getColumn(0);
		column.setCellEditor(new DefaultCellEditor(input));

		final CharterScrollPane scrollTable = new CharterScrollPane(eventsTable);
		scrollTable.setColumnHeader(null);
		scrollTable.setMinimumSize(new Dimension(inputSize * 5, inputSize * 4));

		for (int tableRow = 0; tableRow < events.size(); tableRow++) {
			final EventType event = events.get(tableRow);
			final ItemHolder<EventType> value = new ItemHolder<>(event, event.label);
			tableModel.setValueAt(value, tableRow, 0);
		}

		this.add(scrollTable, inputSize * 5 / 2, getY(row.getAndIncrement()), inputSize * 17 / 2, inputSize * 6);

		final JButton rowAddButton = new JButton(Label.EVENT_ADD.label());
		setDefaultFontSize(rowAddButton);
		rowAddButton.addActionListener(e -> tableModel.addRow(new Vector<Object>(1)));
		this.add(rowAddButton, inputSize * 23 / 2, getY(row.getAndAdd(2)), inputSize * 15 / 2, inputSize);

		final JButton rowRemoveButton = new JButton(Label.GUITAR_BEAT_PANE_EVENT_REMOVE.label());
		setDefaultFontSize(rowRemoveButton);
		rowRemoveButton.addActionListener(e -> {
			if (tableModel.getRowCount() == 0) {
				return;
			}

			int rowToRemove = eventsTable.getEditingRow();
			if (rowToRemove == -1) {
				rowToRemove = eventsTable.getSelectedRow();
				if (rowToRemove == -1) {
					tableModel.removeRow(tableModel.getRowCount() - 1);
					return;
				}
			}

			if (eventsTable.getCellEditor() != null) {
				eventsTable.getCellEditor().cancelCellEditing();
			}
			eventsTable.clearSelection();
			tableModel.removeRow(rowToRemove);
		});

		this.add(rowRemoveButton, inputSize * 23 / 2, getY(row.getAndAdd(2)), inputSize * 15 / 2, inputSize);
	}

	@SuppressWarnings("unchecked")
	private boolean hasValues() {
		if (section != null) {
			return true;
		}
		if (!phraseNameInput.getText().isBlank()) {
			return true;
		}
		if (eventsTable.getRowCount() == 0) {
			return false;
		}

		for (int row = 0; row < eventsTable.getRowCount(); row++) {
			final ItemHolder<EventType> value = (ItemHolder<EventType>) eventsTable.getValueAt(row, 0);
			if (value != null && value.item != null) {
				return true;
			}
		}

		return false;
	}

	@SuppressWarnings("unchecked")
	private void saveAndExit() {
		undoSystem.addUndo(editPlace);

		final Arrangement arrangement = data.arrangement(editPlace);
		String phraseName = phraseNameInput.getText();

		if (!hasValues()) {
			arrangement.eventPoints.remove(eventPoint);
			return;
		}

		if (phraseName.isBlank() && section != null) {
			phraseName = section.label.label();
		}

		eventPoint.section = section;
		eventPoint.phrase = phraseName.isBlank() ? null : phraseName;
		if (!phraseName.isBlank()) {
			Phrase phrase = arrangement.phrases.get(phraseName);
			if (phrase == null) {
				phrase = new Phrase(phraseLevel, phraseSolo);
				arrangement.phrases.put(phraseName, phrase);
			} else {
				phrase.maxDifficulty = phraseLevel;
				phrase.solo = phraseSolo;
			}
		}

		eventPoint.events.clear();
		for (int row = 0; row < eventsTable.getRowCount(); row++) {
			final ItemHolder<EventType> value = (ItemHolder<EventType>) eventsTable.getValueAt(row, 0);
			if (value != null && value.item != null) {
				eventPoint.events.add(value.item);
			}
		}
		eventPoint.events.sort(EventType::compareTo);

		arrangement.clearPhrases();
	}
}
