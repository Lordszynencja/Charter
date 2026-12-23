package log.charter.gui.components.tabs;

import static log.charter.data.config.GraphicalConfig.inputSize;
import static log.charter.gui.components.utils.ComponentUtils.setComponentBounds;
import static log.charter.gui.components.utils.ComponentUtils.setDefaultFontSize;
import static log.charter.gui.components.utils.ComponentUtils.setIcon;
import static log.charter.gui.components.utils.validators.ValueValidator.notBlankValidator;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JSlider;

import log.charter.data.ChartData;
import log.charter.data.config.ChartPanelColors.ColorLabel;
import log.charter.data.config.Config;
import log.charter.data.config.Localization.Label;
import log.charter.data.config.values.AudioConfig;
import log.charter.data.song.Stem;
import log.charter.gui.chartPanelDrawers.common.waveform.WaveFormDrawer;
import log.charter.gui.components.containers.RowedPanel;
import log.charter.gui.components.simple.FieldWithLabel;
import log.charter.gui.components.simple.FieldWithLabel.LabelPosition;
import log.charter.gui.components.simple.TextInputWithValidation;
import log.charter.gui.components.utils.ComponentUtils;
import log.charter.gui.components.utils.ComponentUtils.ConfirmAnswer;
import log.charter.gui.components.utils.PaneSizesBuilder;
import log.charter.gui.components.utils.RowedPosition;
import log.charter.gui.components.utils.validators.BigDecimalValueValidator;
import log.charter.gui.lookAndFeel.CharterBalanceSliderUI;
import log.charter.gui.lookAndFeel.CharterBalanceSliderUI.BalanceSliderListener;
import log.charter.gui.lookAndFeel.CharterSliderUI;
import log.charter.gui.lookAndFeel.IconMaker;
import log.charter.services.CharterContext.Initiable;
import log.charter.services.data.ProjectAudioHandler;

public class AudioTab extends RowedPanel implements Initiable {
	private static final BufferedImage deleteIcon = IconMaker.createIcon(17, 17, //
			new int[][] { //
					{ 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0 }, //
					{ 0, 1, 2, 2, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 1, 0 }, //
					{ 1, 2, 2, 2, 2, 1, 0, 0, 0, 0, 0, 1, 2, 2, 2, 2, 1 }, //
					{ 1, 2, 2, 2, 2, 2, 1, 0, 0, 0, 1, 2, 2, 2, 2, 2, 1 }, //
					{ 0, 1, 2, 2, 2, 2, 2, 1, 0, 1, 2, 2, 2, 2, 2, 1, 0 }, //
					{ 0, 0, 1, 2, 2, 2, 2, 2, 1, 2, 2, 2, 2, 2, 1, 0, 0 }, //
					{ 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0, 0 }, //
					{ 0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0, 0, 0 }, //
					{ 0, 0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 1, 0, 0, 0, 0, 0 }, //
					{ 0, 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0, 0, 0 }, //
					{ 0, 0, 0, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 1, 0, 0, 0 }, //
					{ 0, 0, 1, 2, 2, 2, 2, 2, 1, 2, 2, 2, 2, 2, 1, 0, 0 }, //
					{ 0, 1, 2, 2, 2, 2, 2, 1, 0, 1, 2, 2, 2, 2, 2, 1, 0 }, //
					{ 1, 2, 2, 2, 2, 2, 1, 0, 0, 0, 1, 2, 2, 2, 2, 2, 1 }, //
					{ 1, 2, 2, 2, 2, 1, 0, 0, 0, 0, 0, 1, 2, 2, 2, 2, 1 }, //
					{ 0, 1, 2, 2, 1, 0, 0, 0, 0, 0, 0, 0, 1, 2, 2, 1, 0 }, //
					{ 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 0, 0 } },
			new Color[] { //
					new Color(0, 0, 0, 0), //
					new Color(64, 0, 0, 255), //
					new Color(255, 0, 0, 255) });

	private class AudioStemRow {
		private final int id;

		private final Stem stem;

		private JCheckBox selected;
		private TextInputWithValidation label;
		private FieldWithLabel<TextInputWithValidation> offsetField;
		private JSlider volumeSlider;
		private JButton deleteButton;

		public AudioStemRow(final RowedPosition position) {
			this(-1, new Stem(Label.MAIN_AUDIO.label(), null, true), position);
		}

		private AudioStemRow(final int id, final Stem stem, final RowedPosition position) {
			this.id = id;
			this.stem = stem;

			addCheckBox(position);
			addName(position);
			addVolume(position);
			if (id >= 0) {
				addOffset(position, true);
				addDelete(position);
			} else {
				addOffset(position, false);
			}
		}

		private void addCheckBox(final RowedPosition position) {
			selected = new JCheckBox();
			selected.setSelected(projectAudioHandler.getSelectedStem() == id);
			selected.addActionListener(e -> {
				final int stemToSelect = projectAudioHandler.getSelectedStem() == id ? -1 : id;
				projectAudioHandler.selectStem(stemToSelect);

				for (int i = 0; i < stemRows.size(); i++) {
					stemRows.get(i).selected.setSelected((i - 1) == stemToSelect);
				}
			});

			AudioTab.this.addWithSettingSize(selected, position, inputSize, inputSize / 2, inputSize);
		}

		private void addName(final RowedPosition position) {
			label = new TextInputWithValidation(stem.name, 0, notBlankValidator(Label.NAME_CANT_BE_EMPTY),
					(final String v) -> stem.name = v, false);
			setDefaultFontSize(label);

			if (id == -1) {
				label.setEditable(false);
				label.setEnabled(false);
			}

			AudioTab.this.addWithSettingSize(label, position, inputSize * 5, inputSize / 2, inputSize);
		}

		private void setVolume(final double newVolume) {
			if (id < 0) {
				AudioConfig.volume = newVolume;
				Config.markChanged();
			} else {
				stem.volume = newVolume;
			}
		}

		private void addVolume(final RowedPosition position) {
			final double volume = id < 0 ? AudioConfig.volume : stem.volume;
			final int sliderPosition = volume <= 0 ? 0//
					: volume >= 1 ? 100//
							: (int) (volume * 100);

			volumeSlider = new JSlider(0, 100, sliderPosition);
			volumeSlider.addChangeListener(e -> setVolume(volumeSlider.getValue() / 100.0));
			volumeSlider.setFocusable(false);
			volumeSlider.setBackground(getBackground());

			AudioTab.this.addWithSettingSize(volumeSlider, position, inputSize * 5, inputSize / 2, inputSize);
			volumeSlider.setUI(new CharterSliderUI());
		}

		private void changeStemOffset(final double newOffset) {
			projectAudioHandler.addStemOffset(id, newOffset - stem.offset);

			if (projectAudioHandler.getSelectedStem() == id) {
				waveFormDrawer.recalculateMap();
			}
		}

		private void addOffset(final RowedPosition position, final boolean editable) {
			final double offset = id < 0 ? chartData.songChart.mainAudioOffsetAdded : stem.offset;

			final BigDecimal value = BigDecimal.valueOf(offset * 1000).setScale(2, RoundingMode.HALF_UP);
			final BigDecimalValueValidator validator = new BigDecimalValueValidator(
					BigDecimal.valueOf(-projectAudioHandler.audioStemLength(id)),
					BigDecimal.valueOf(projectAudioHandler.audioLengthMs()), false);
			final TextInputWithValidation input = TextInputWithValidation.generateForBigDecimal(value, 0, validator,
					v -> changeStemOffset(v.doubleValue() / 1000), false);
			input.setEditable(editable);
			input.setEnabled(editable);

			offsetField = new FieldWithLabel<>(Label.OFFSET_MS_FIELD, inputSize * 4, inputSize * 5 / 2, inputSize,
					input, LabelPosition.LEFT_CLOSE);

			AudioTab.this.add(offsetField, position);
		}

		private void addDelete(final RowedPosition position) {
			deleteButton = new JButton();
			setIcon(deleteButton, deleteIcon);
			deleteButton.addActionListener(e -> {
				final ConfirmAnswer answer = ComponentUtils.askYesNo(AudioTab.this,
						Label.REMOVE_STEM_CONFIRMATION_TITLE, Label.REMOVE_STEM_CONFIRMATION, stem.name);
				if (answer == ConfirmAnswer.YES) {
					projectAudioHandler.removeStem(id);
					refreshStems();
				}
			});

			AudioTab.this.addWithSettingSize(deleteButton, position, inputSize, inputSize, inputSize);
		}

		private void remove() {
			AudioTab.this.remove(selected);
			AudioTab.this.remove(label);
			AudioTab.this.remove(volumeSlider);
			AudioTab.this.remove(offsetField);
			if (deleteButton != null) {
				AudioTab.this.remove(deleteButton);
			}
		}
	}

	private static final long serialVersionUID = 1L;

	private ChartData chartData;
	private ProjectAudioHandler projectAudioHandler;
	private WaveFormDrawer waveFormDrawer;

	private final FieldWithLabel<JSlider> balanceSlider;

	private final List<AudioStemRow> stemRows = new ArrayList<>();

	public AudioTab() {
		super(new PaneSizesBuilder(0).build());

		setBackground(ColorLabel.BASE_BG_2.color());

		final RowedPosition position = new RowedPosition(inputSize, sizes);
		balanceSlider = addBalanceSlider(position);
	}

	private FieldWithLabel<JSlider> addBalanceSlider(final RowedPosition position) {
		final JSlider balanceSlider = new JSlider(-100, 100);
		balanceSlider.setValue(0);

		final BalanceSliderListener balancesliderListener = new BalanceSliderListener(balanceSlider);
		balanceSlider.addMouseListener(balancesliderListener);
		balanceSlider.addChangeListener(balancesliderListener);
		balanceSlider.setFocusable(false);
		balanceSlider.setUI(new CharterBalanceSliderUI());
		balanceSlider.setBackground(getBackground());
		balanceSlider.setForeground(ColorLabel.AUDIO_BALANCE_CENTER.color());

		final FieldWithLabel<JSlider> sliderWithLabel = new FieldWithLabel<>(Label.BALANCE, inputSize * 5,
				inputSize * 10, inputSize, balanceSlider, LabelPosition.LEFT);
		sliderWithLabel.label.setForeground(ColorLabel.BASE_TEXT.color());

		add(sliderWithLabel, position);

		return sliderWithLabel;
	}

	@Override
	public void init() {
		balanceSlider.field.setValue(AudioConfig.balance);
		balanceSlider.field.repaint();

		refreshStems();
	}

	public void refreshStems() {
		if (!stemRows.isEmpty()) {
			for (final AudioStemRow stemRow : stemRows) {
				stemRow.remove();
			}

			stemRows.clear();
		}

		final RowedPosition position = new RowedPosition(inputSize, sizes);
		position.newRow();

		stemRows.add(new AudioStemRow(position));
		position.newRow();

		final List<Stem> stems = chartData.songChart.stems;
		for (int i = 0; i < stems.size(); i++) {
			stemRows.add(new AudioStemRow(i, stems.get(i), position));
			position.newRow();
		}

		repaint();
	}

	public void recalculateSizes() {
		sizes.setDefaultSizes();

		setComponentBounds(this, 0, 0, inputSize * 48, sizes.getY(chartData.songChart.stems.size() + 2));

		ComponentUtils.resize(balanceSlider, inputSize, inputSize / 2, inputSize * 3, inputSize * 10);
		refreshStems();
	}
}
