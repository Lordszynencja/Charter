package log.charter.gui.panes.songSettings;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static log.charter.data.ChordTemplateFingerSetter.setSuggestedFingers;
import static log.charter.data.config.GraphicalConfig.inputSize;
import static log.charter.data.song.configs.Tuning.getStringDistanceFromC0;
import static log.charter.gui.components.utils.ComponentUtils.numberFilter;
import static log.charter.gui.components.utils.ComponentUtils.setDefaultFontSize;
import static log.charter.gui.components.utils.TextInputSelectAllOnFocus.addSelectTextOnFocus;
import static log.charter.util.SoundUtils.soundToFullName;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

import log.charter.data.ChartData;
import log.charter.data.config.Localization.Label;
import log.charter.data.config.values.InstrumentConfig;
import log.charter.data.song.Arrangement;
import log.charter.data.song.Arrangement.ArrangementSubtype;
import log.charter.data.song.ChordTemplate;
import log.charter.data.song.configs.Tuning;
import log.charter.data.song.configs.Tuning.TuningType;
import log.charter.data.song.notes.Chord;
import log.charter.data.song.notes.ChordNote;
import log.charter.data.song.notes.Note;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.containers.ParamsPane;
import log.charter.gui.components.simple.CharterSelect;
import log.charter.gui.components.simple.FieldWithLabel;
import log.charter.gui.components.simple.FieldWithLabel.LabelPosition;
import log.charter.gui.components.simple.TextInputWithValidation;
import log.charter.gui.components.utils.validators.IntegerValueValidator;
import log.charter.gui.menuHandlers.CharterMenuBar;
import log.charter.io.rs.xml.song.ArrangementType;
import log.charter.services.data.fixers.ArrangementFixer;
import log.charter.services.data.selection.SelectionManager;
import log.charter.sound.data.AudioUtils;

public class ArrangementSettingsPane extends ParamsPane {
	private static final long serialVersionUID = -3193534671039163160L;

	private final ArrangementFixer arrangementFixer;
	private final CharterMenuBar charterMenuBar;
	private final ChartData chartData;
	private final CharterFrame charterFrame;
	private final SelectionManager selectionManager;

	private final JLabel centOffsetLabel;
	private CharterSelect<TuningType> tuningSelect;
	private TextInputWithValidation stringsInput;
	private FieldWithLabel<JCheckBox> pickedBassField;
	private final int tuningInputsRow;
	private final List<TextInputWithValidation> tuningInputs = new ArrayList<>();
	private final List<JLabel> tuningLabels = new ArrayList<>();
	private FieldWithLabel<JCheckBox> moveFrets;

	private ArrangementType arrangementType;
	private ArrangementSubtype arrangementSubtype;
	private String startingTone;
	private BigDecimal centOffset;
	private Tuning tuning;
	private int capo;
	private boolean pickedBass;

	boolean ignoreEvents = false;

	public ArrangementSettingsPane(final ArrangementFixer arrangementFixer, final CharterMenuBar charterMenuBar,
			final ChartData chartData, final CharterFrame frame, final SelectionManager selectionManager,
			final Runnable onCancel, final boolean newArrangement) {
		super(frame, Label.ARRANGEMENT_OPTIONS_PANE, inputSize * 20);

		this.arrangementFixer = arrangementFixer;
		this.charterMenuBar = charterMenuBar;
		this.chartData = chartData;
		charterFrame = frame;
		this.selectionManager = selectionManager;

		final Arrangement arrangement = chartData.arrangement();
		arrangementType = arrangement.arrangementType;
		arrangementSubtype = arrangement.arrangementSubtype;
		startingTone = arrangement.startingTone;
		tuning = new Tuning(arrangement.tuning);
		centOffset = arrangement.centOffset;
		capo = arrangement.capo;
		pickedBass = arrangement.pickedBass;

		final AtomicInteger row = new AtomicInteger(0);
		addArrangmentType(row);
		addArrangmentSubtype(row);

		addStringConfigValue(row.getAndIncrement(), inputSize, 0, Label.STARTING_TONE, startingTone, inputSize * 5,
				this::validateBaseTone, val -> startingTone = val, false);
		addStringConfigValue(row.get(), inputSize, 0, Label.TUNING_PITCH,
				formatPitch(AudioUtils.centsToPitch(440, centOffset.doubleValue())), inputSize * 5,
				this::validateTuningPitch, this::setTuningPitch, false);
		getPart(-1).addKeyListener(numberFilter);

		centOffsetLabel = new JLabel("", JLabel.LEFT);
		setDefaultFontSize(centOffsetLabel);
		setCentsValue();
		add(centOffsetLabel, inputSize * 10, getY(row.getAndIncrement()), inputSize * 15 / 2, inputSize);

		row.incrementAndGet();
		addTuningSelect(row);
		addStringsCapo(row);
		addPickedBass(row);

		row.incrementAndGet();
		tuningInputsRow = row.getAndAdd(2);
		addTuningInputsAndLabels();
		setTuningValuesAndLabels();

		if (newArrangement) {
			moveFrets = null;
		} else {
			addMoveFretsCheckbox(row);
		}

		setOnFinish(this::saveAndExit, onCancel);
		addDefaultFinish(row.incrementAndGet());
	}

	private String validateBaseTone(final String text) {
		if (text == null || text.isEmpty()) {
			return Label.VALUE_CANT_BE_EMPTY.label();
		}

		return null;
	}

	private String validateTuningPitch(final String text) {
		if (text == null || text.isBlank()) {
			return Label.VALUE_CANT_BE_EMPTY.label();
		}
		Double pitch;
		try {
			pitch = Double.valueOf(text.replace(',', '.'));
		} catch (final NumberFormatException e) {
			return Label.VALUE_NUMBER_EXPECTED.label();
		}
		if (pitch <= 0) {
			return Label.PITCH_MUST_BE_POSITIVE.label();
		}

		return null;
	}

	private String formatPitch(final double pitch) {
		return "%.2f".formatted(pitch).replace(",", ".");
	}

	private void setCentsValue() {
		final String text = Label.CENTS.format("%+.2f".formatted(centOffset).replace(",", "."));
		centOffsetLabel.setText(text);
	}

	private void setTuningPitch(final String pitch) {
		final double tuningPitch = Double.valueOf(pitch);
		final double cents = AudioUtils.pitchToCents(440, tuningPitch);
		centOffset = new BigDecimal(cents).setScale(2, RoundingMode.HALF_UP);
		setCentsValue();
	}

	private void setArrangementType(final ArrangementType newArrangementType) {
		final ArrangementType oldArrangementType = arrangementType;
		arrangementType = newArrangementType;

		pickedBassField.setVisible(arrangementType == ArrangementType.Bass);
		pickedBassField.repaint();
		if (oldArrangementType != ArrangementType.Bass && arrangementType == ArrangementType.Bass) {
			stringsInput.setText("4");
		} else if (oldArrangementType == ArrangementType.Bass && arrangementType != ArrangementType.Bass) {
			stringsInput.setText("6");
		}
		updateTuningsList();

		setTuningLabels();
	}

	private void addArrangmentType(final AtomicInteger row) {
		final CharterSelect<ArrangementType> input = new CharterSelect<>(ArrangementType.values(), arrangementType,
				v -> v.label.label(), this::setArrangementType);
		setDefaultFontSize(input);

		addLabel(row.get(), inputSize, Label.ARRANGEMENT_OPTIONS_TYPE, 0);
		add(input, inputSize * 15 / 2, getY(row.getAndIncrement()), inputSize * 8, inputSize);
	}

	private void setArrangementSubtype(final ArrangementSubtype newArrangementSubtype) {
		arrangementSubtype = newArrangementSubtype;
	}

	private void addArrangmentSubtype(final AtomicInteger row) {
		final CharterSelect<ArrangementSubtype> input = new CharterSelect<>(ArrangementSubtype.values(),
				arrangementSubtype, v -> v.label.label(), this::setArrangementSubtype);
		setDefaultFontSize(input);

		addLabel(row.get(), inputSize, Label.ARRANGEMENT_OPTIONS_SUBTYPE, 0);
		add(input, inputSize * 15 / 2, getY(row.getAndIncrement()), inputSize * 8, inputSize);
	}

	private void updateTuningsList() {
		tuningSelect.changeItemList(
				TuningType.getTuningTypesAvailable(arrangementType.isBass(tuning.strings()), tuning.strings()));

		tuning = new Tuning(tuningSelect.getSelectedValue(), tuning.strings());
	}

	private void addTuningSelect(final AtomicInteger row) {
		tuningSelect = new CharterSelect<>(
				TuningType.getTuningTypesAvailable(arrangementType.isBass(tuning.strings()), tuning.strings()),
				tuning.tuningType, v -> v.name, this::onTuningSelected);
		setDefaultFontSize(tuningSelect);

		addLabel(row.get(), inputSize, Label.ARRANGEMENT_OPTIONS_TUNING_TYPE, 0);
		this.add(tuningSelect, inputSize * 4, getY(row.getAndIncrement()), inputSize * 10, inputSize);
	}

	private void addStringsCapo(final AtomicInteger row) {
		addIntegerConfigValue(row.get(), inputSize, 0, Label.ARRANGEMENT_OPTIONS_STRINGS, tuning.strings(), inputSize,
				new IntegerValueValidator(1, InstrumentConfig.maxStrings, false), //
				this::onTuningStringsChanged, false);
		stringsInput = (TextInputWithValidation) getPart(-1);
		stringsInput.setHorizontalAlignment(JTextField.CENTER);
		addSelectTextOnFocus(stringsInput);

		addIntegerConfigValue(row.get(), inputSize * 6, 0, Label.ARRANGEMENT_OPTIONS_CAPO, capo, inputSize * 3 / 2,
				new IntegerValueValidator(0, InstrumentConfig.frets, false), //
				val -> capo = val, //
				false);
		final TextInputWithValidation capoInput = (TextInputWithValidation) getPart(-1);
		capoInput.setHorizontalAlignment(JTextField.CENTER);
		addSelectTextOnFocus(capoInput);
	}

	private void addPickedBass(final AtomicInteger row) {
		final JCheckBox checkbox = new JCheckBox();
		checkbox.setSelected(pickedBass);
		checkbox.addActionListener(e -> pickedBass = checkbox.isSelected());

		pickedBassField = new FieldWithLabel<>(Label.PICKED_BASS, inputSize * 4, inputSize, inputSize, checkbox,
				LabelPosition.LEFT_CLOSE);
		pickedBassField.setVisible(arrangementType == ArrangementType.Bass);
		add(pickedBassField, inputSize * 17 / 2, getY(row.get()), pickedBassField.getWidth(),
				pickedBassField.getHeight());
	}

	private void addTuningInputsAndLabels() {
		for (int i = 0; i < InstrumentConfig.maxStrings; i++) {
			final int string = i;
			final int x = inputSize + i * inputSize * 2;

			addIntegerConfigValue(tuningInputsRow, x, 0, null, 0, inputSize, //
					new IntegerValueValidator(-48, 48, false), //
					val -> onTuningValueChanged(string, val), //
					false);
			final TextInputWithValidation tuningInput = (TextInputWithValidation) getPart(-1);
			tuningInput.setHorizontalAlignment(JTextField.CENTER);
			addSelectTextOnFocus(tuningInput);
			setDefaultFontSize(tuningInput);
			tuningInputs.add(tuningInput);

			final JLabel label = new JLabel("", JLabel.CENTER);
			setDefaultFontSize(label);
			add(label, x - inputSize / 4, getY(tuningInputsRow + 1), inputSize * 3 / 2, inputSize);

			tuningLabels.add(label);

			if (i >= tuning.strings()) {
				this.remove(tuningInput);
				this.remove(label);
			}
		}
	}

	private void setTuningValuesAndLabels() {
		final boolean bass = arrangementType.isBass(tuning.strings());
		final int[] tuningValues = tuning.getTuning();
		for (int string = 0; string < tuningValues.length; string++) {
			final int value = tuningValues[string];
			final int distanceFromC0 = value + getStringDistanceFromC0(string, tuning.strings(), bass);
			final String name = soundToFullName(distanceFromC0, true);

			tuningInputs.get(string).setTextWithoutEvent("" + value);
			tuningLabels.get(string).setText(name);
		}
	}

	private void setTuningLabels() {
		final boolean bass = arrangementType.isBass(tuning.strings());
		final int[] tuningValues = tuning.getTuning();
		for (int string = 0; string < tuningValues.length; string++) {
			final int distanceFromC0 = tuningValues[string] + getStringDistanceFromC0(string, tuning.strings(), bass);

			tuningLabels.get(string).setText(soundToFullName(distanceFromC0, true));
		}
	}

	private void addMoveFretsCheckbox(final AtomicInteger row) {
		final JCheckBox checkbox = new JCheckBox();
		checkbox.setSelected(true);

		moveFrets = new FieldWithLabel<>(Label.ARRANGEMENT_OPTIONS_MOVE_FRETS, inputSize / 4, inputSize, inputSize,
				checkbox, LabelPosition.RIGHT_PACKED);
		add(moveFrets, inputSize, getY(row.getAndIncrement()), inputSize * 10, inputSize);
	}

	private void onTuningSelected(final TuningType newTuningType) {
		if (ignoreEvents) {
			return;
		}

		ignoreEvents = true;
		tuning = new Tuning(newTuningType == null ? TuningType.CUSTOM : newTuningType, tuning.strings());

		setTuningValuesAndLabels();

		ignoreEvents = false;
	}

	private void onTuningStringsChanged(final int newStrings) {
		if (ignoreEvents) {
			return;
		}

		ignoreEvents = true;
		final int oldStrings = tuning.strings();
		tuning.strings(newStrings);
		updateTuningsList();

		for (int i = oldStrings; i < newStrings; i++) {
			final int x = inputSize * (i * 2 + 1);
			this.add(tuningInputs.get(i), x, getY(tuningInputsRow), inputSize, inputSize);
			this.add(tuningLabels.get(i), x - inputSize / 4, getY(tuningInputsRow + 1), inputSize * 3 / 2, inputSize);
		}

		for (int i = newStrings; i < oldStrings; i++) {
			this.remove(tuningInputs.get(i));
			this.remove(tuningLabels.get(i));
		}
		setTuningValuesAndLabels();

		repaint();

		ignoreEvents = false;
	}

	private void onTuningValueChanged(final int string, final int newValue) {
		if (ignoreEvents) {
			return;
		}

		ignoreEvents = true;

		final int[] tuningValues = new int[tuning.strings()];
		for (int i = 0; i < tuningValues.length; i++) {
			tuningValues[i] = Integer.valueOf(tuningInputs.get(i).getText());
		}

		final TuningType tuningType = TuningType.fromTuning(tuningValues,
				TuningType.getTuningTypesAvailable(arrangementType.isBass(tuning.strings()), tuning.strings()));
		tuning = new Tuning(tuningType, tuning.strings(), tuningValues);
		tuningSelect.setSelectedValue(tuning.tuningType);
		final boolean bass = arrangementType.isBass(tuning.strings());
		final int distanceFromC0 = newValue + getStringDistanceFromC0(string, tuning.strings(), bass);
		tuningLabels.get(string).setText(soundToFullName(distanceFromC0, newValue > 0));

		ignoreEvents = false;
	}

	private void changeChordTemplate(final ChordTemplate chordTemplate, final int[] fretsDifference) {
		boolean templateChanged = false;
		for (final int string : new ArrayList<>(chordTemplate.frets.keySet())) {
			if (string >= 0 && string < tuning.strings() && fretsDifference[string] != 0) {
				templateChanged = true;
				int newFret = chordTemplate.frets.get(string) + fretsDifference[string];
				if (newFret < 0) {
					newFret = 0;
				}
				chordTemplate.frets.put(string, newFret);
			}
		}

		if (templateChanged) {
			setSuggestedFingers(chordTemplate);
		}
	}

	private void saveAndExit() {
		final Arrangement arrangement = chartData.arrangement();

		if (moveFrets != null && moveFrets.field.isSelected()) {
			final int[] fretsDifference = new int[tuning.strings()];
			final int[] tuningBefore = arrangement.tuning.getTuning();
			final int[] tuningAfter = tuning.getTuning();
			for (int string = 0; string < tuning.strings(); string++) {
				fretsDifference[string] = arrangement.tuning.strings() <= string ? 0
						: tuningBefore[string] - tuningAfter[string];
			}

			arrangement.chordTemplates.forEach(chordTemplate -> changeChordTemplate(chordTemplate, fretsDifference));

			arrangement.levels.forEach(level -> {
				level.sounds.forEach(sound -> {
					if (sound.isNote()) {
						final Note note = sound.note();
						if (note.string >= tuning.strings()) {
							note.string = tuning.strings() - 1;
						} else {
							note.fret = min(InstrumentConfig.frets,
									max(0, note.fret + fretsDifference[sound.note().string]));
							if (note.slideTo != null) {
								note.slideTo = min(InstrumentConfig.frets,
										max(1, note.slideTo + fretsDifference[sound.note().string]));
							}
						}
					} else {
						final Chord chord = sound.chord();

						for (final Entry<Integer, ChordNote> chordNote : chord.chordNotes.entrySet()) {
							final ChordNote note = chordNote.getValue();
							if (note.slideTo != null) {
								note.slideTo = min(InstrumentConfig.frets,
										max(1, note.slideTo + fretsDifference[chordNote.getKey()]));
							}
						}
					}
				});
			});
		}

		arrangement.arrangementType = arrangementType;
		arrangement.arrangementSubtype = arrangementSubtype;
		arrangement.startingTone = startingTone;
		arrangement.centOffset = centOffset;
		arrangement.tuning = tuning;
		arrangement.capo = capo;
		arrangement.pickedBass = pickedBass;

		selectionManager.clear();

		arrangementFixer.fixArrangement(arrangement);

		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
	}
}
