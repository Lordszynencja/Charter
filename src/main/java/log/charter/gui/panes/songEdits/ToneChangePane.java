package log.charter.gui.panes.songEdits;

import static log.charter.gui.components.simple.TextInputWithValidation.errorBackground;
import static log.charter.gui.components.simple.TextInputWithValidation.errorBackgroundBorder;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import log.charter.data.ChartData;
import log.charter.data.config.Localization.Label;
import log.charter.data.config.values.DebugConfig;
import log.charter.data.song.Arrangement;
import log.charter.data.song.ToneChange;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.containers.ParamsPane;
import log.charter.gui.components.simple.AutocompleteInput;
import log.charter.gui.components.utils.PaneSizesBuilder;
import log.charter.gui.lookAndFeel.CharterTextFieldUI;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.util.CollectionUtils;

public class ToneChangePane extends ParamsPane implements DocumentListener {
	private static final long serialVersionUID = -4754359602173894487L;

	public static int toneLimit() {
		return DebugConfig.enableExtendedToneList ? 26 : 4;
	}

	private final ChartData chartData;
	private final UndoSystem undoSystem;
	private final EditPlace editPlace;

	private final AutocompleteInput<String> toneNameInput;
	private boolean error;
	private Color toneNameInputBackgroundColor;

	private final ToneChange toneChange;

	private String toneName;

	public ToneChangePane(final ChartData chartData, final CharterFrame frame, final UndoSystem undoSystem,
			final EditPlace editPlace, final ToneChange toneChange, final Runnable onCancel) {
		super(frame, Label.TONE_CHANGE_PANE, new PaneSizesBuilder(400).rowHeight(25).build());
		this.chartData = chartData;
		this.undoSystem = undoSystem;
		this.editPlace = editPlace;

		this.toneChange = toneChange;

		toneName = toneChange.toneName;

		int row = 0;
		toneNameInput = new AutocompleteInput<>(this, 250, toneName, this::getPossibleValues, s -> s, this::onSelect);
		toneNameInput.getDocument().addDocumentListener(this);
		final int labelWidth = addLabel(row, 20, Label.TONE_CHANGE_TONE_NAME, 0);
		add(toneNameInput, 20 + labelWidth + 3, getY(row++), 250, 25);

		row += 2;
		this.setOnFinish(this::saveAndExit, onCancel);
		addDefaultFinish(row);
	}

	private List<String> getPossibleValues(final String name) {
		final String nameFilter = name.toLowerCase();

		final List<String> tones = chartData.arrangement(editPlace).tones.stream()//
				.filter(toneName -> toneName.toLowerCase().contains(nameFilter))//
				.collect(Collectors.toCollection(ArrayList::new));

		final String startingTone = chartData.arrangement(editPlace).startingTone;
		if (!tones.contains(startingTone) && startingTone.toLowerCase().contains(nameFilter)) {
			tones.add(startingTone);
		}

		return tones;
	}

	@Override
	public void insertUpdate(final DocumentEvent e) {
		changedUpdate(e);
	}

	@Override
	public void removeUpdate(final DocumentEvent e) {
		changedUpdate(e);
	}

	private boolean isToneOverLimit(final String name) {
		final Arrangement arrangement = chartData.arrangement(editPlace);
		if (arrangement.tones.contains(name)) {
			return false;
		}
		if (arrangement.tones.size() < toneLimit()) {
			return false;
		}
		if (arrangement.toneChanges.stream()//
				.filter(c -> c != toneChange)//
				.map(t -> t.toneName)//
				.collect(Collectors.toCollection(HashSet::new)).size() < toneLimit()) {
			return false;
		}

		return true;
	}

	@Override
	public void changedUpdate(final DocumentEvent e) {
		if (error) {
			toneNameInput.setToolTipText(null);
			toneNameInput.setBorder(CharterTextFieldUI.defaultBorder());
			toneNameInput.setBackground(toneNameInputBackgroundColor);
			error = false;
		}

		final String name = toneNameInput.getText();

		if (isToneOverLimit(name) && !name.isEmpty()) {
			error = true;
			toneNameInputBackgroundColor = toneNameInput.getBackground();
			toneNameInput.setBorder(CharterTextFieldUI.defaultBorder(errorBackgroundBorder));
			toneNameInput.setBackground(errorBackground);
			toneNameInput.setToolTipText(Label.TONE_NAME_PAST_LIMIT.label());

			return;
		}

		toneName = name;
	}

	private void onSelect(final String name) {
		toneNameInput.setTextWithoutUpdate(name);
	}

	private boolean saveAndExit() {
		if (error) {
			return false;
		}

		undoSystem.addUndo(editPlace);

		final Arrangement arrangement = chartData.arrangement(editPlace);
		if (toneName == null || toneName.isEmpty()) {
			arrangement.toneChanges.remove(toneChange);
			if (!CollectionUtils.contains(arrangement.toneChanges,
					toneChange -> toneChange.toneName.equals(this.toneChange.toneName))) {
				arrangement.tones.remove(toneChange.toneName);
			}
		} else {
			toneChange.toneName = toneName;
		}

		arrangement.tones = arrangement.toneChanges.stream()//
				.map(t -> t.toneName)//
				.collect(Collectors.toCollection(HashSet::new));

		return true;
	}

}
