package log.charter.gui.components.tabs.selectionEditor;

import static log.charter.data.config.GraphicalConfig.inputSize;
import static log.charter.gui.components.tabs.selectionEditor.CurrentSelectionEditor.getSingleValue;

import java.util.List;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;

import log.charter.data.ChartData;
import log.charter.data.config.Localization.Label;
import log.charter.data.song.Arrangement;
import log.charter.data.song.ChordTemplate;
import log.charter.data.song.HandShape;
import log.charter.data.types.PositionType;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.tabs.chordEditor.ChordTemplatesEditorTab;
import log.charter.gui.components.tabs.selectionEditor.chords.ChordTemplateEditor;
import log.charter.gui.components.utils.ComponentUtils;
import log.charter.services.data.GuitarSoundsHandler;
import log.charter.services.data.fixers.DuplicatedChordTemplatesRemover;
import log.charter.services.data.fixers.UnusedChordTemplatesRemover;
import log.charter.services.data.selection.ISelectionAccessor;
import log.charter.services.data.selection.Selection;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.mouseAndKeyboard.KeyboardHandler;

public class HandShapeSelectionEditor extends ChordTemplateEditor {
	private JButton setTemplateButton;
	private JLabel arpeggioLabel;
	private JCheckBox arpeggioCheckBox;
	private JLabel forceArpeggioInRSLabel;
	private JCheckBox forceArpeggioInRSCheckBox;

	private ChartData chartData;
	private CharterFrame charterFrame;
	private ChordTemplatesEditorTab chordTemplatesEditorTab;
	private GuitarSoundsHandler guitarSoundsHandler;
	private KeyboardHandler keyboardHandler;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	private ChordTemplate chordTemplate = new ChordTemplate();

	public HandShapeSelectionEditor(final CurrentSelectionEditor parent) {
		super(parent, true);
	}

	public void addTo(final CurrentSelectionEditor parent) {
		super.init(chartData, charterFrame, keyboardHandler, () -> chordTemplate, this::templateEdited);

		addChordNameSuggestionButton(100, 0);
		addSetTemplateButton(300, 0);

		addChordNameInput(20, 1);

		parent.addCheckbox(2, 20, 70, Label.ARPEGGIO, false, val -> {
			chordTemplate.arpeggio = val;

			if (!val) {
				forceArpeggioInRSCheckBox.setSelected(false);
				chordTemplate.forceArpeggioInRS = false;
			}
			forceArpeggioInRSCheckBox.setEnabled(val);

			templateEdited();
		});
		arpeggioLabel = (JLabel) parent.getPart(-2);
		arpeggioCheckBox = (JCheckBox) parent.getPart(-1);
		parent.addCheckbox(2, 130, 30, Label.FORCE_ARPEGGIO_IN_RS, false, val -> {
			chordTemplate.forceArpeggioInRS = val;
			templateEdited();
		});
		forceArpeggioInRSLabel = (JLabel) parent.getPart(-2);
		forceArpeggioInRSCheckBox = (JCheckBox) parent.getPart(-1);

		addChordTemplateEditor(20, 4);

		hideFields();
	}

	private void addSetTemplateButton(final int x, final int row) {
		setTemplateButton = new JButton(Label.SET_TEMPLATE_ON_CHORDS.label());
		setTemplateButton.addActionListener(
				a -> guitarSoundsHandler.setHandShapeTemplateOnChordsForHandShapes(chartData.defaultEditPlace()));

		parent.addWithSettingSize(setTemplateButton, x, parent.sizes.getY(row), 150, 20);
	}

	private void templateEdited() {
		undoSystem.addUndo(chartData.defaultEditPlace());

		final Arrangement arrangement = chartData.arrangement();
		final int templateId = arrangement.getChordTemplateIdWithSave(chordTemplate);

		final List<HandShape> handShapes = selectionManager.getSelectedElements(chartData.defaultEditPlace(),
				PositionType.HAND_SHAPE);
		for (final HandShape handShape : handShapes) {
			handShape.templateId = templateId;
		}

		DuplicatedChordTemplatesRemover.remove(arrangement);
		UnusedChordTemplatesRemover.remove(arrangement);
		chordTemplatesEditorTab.refreshTemplates();
	}

	private void setVisibility(final boolean visibility) {
		setTemplateButton.setVisible(visibility);
		arpeggioLabel.setVisible(visibility);
		arpeggioCheckBox.setVisible(visibility);
		forceArpeggioInRSLabel.setVisible(visibility);
		forceArpeggioInRSCheckBox.setVisible(visibility);
	}

	@Override
	public void showFields() {
		super.showFields();
		setVisibility(true);
	}

	@Override
	public void hideFields() {
		super.hideFields();
		setVisibility(false);
	}

	private void setEmptyTemplate() {
		chordTemplate = new ChordTemplate();
		setCurrentValuesInInputs();
		arpeggioCheckBox.setSelected(false);
		forceArpeggioInRSCheckBox.setSelected(false);
		forceArpeggioInRSCheckBox.setEnabled(false);
	}

	public void selectionChanged(final ISelectionAccessor<HandShape> selectedHandShapesAccessor) {
		final List<Selection<HandShape>> selected = selectedHandShapesAccessor
				.getSelected(chartData.defaultEditPlace());

		final Integer templateId = getSingleValue(selected, selection -> selection.selectable.templateId, null);
		if (templateId == null) {
			setEmptyTemplate();
			return;
		}

		chordTemplate = new ChordTemplate(chartData.chordTemplates().get(templateId));
		setCurrentValuesInInputs();
		arpeggioCheckBox.setSelected(chordTemplate.arpeggio);
		forceArpeggioInRSCheckBox.setSelected(chordTemplate.forceArpeggioInRS);
		forceArpeggioInRSCheckBox.setEnabled(chordTemplate.arpeggio);
	}

	public void recalculateSizes() {
		ComponentUtils.resize(setTemplateButton, inputSize * 31 / 2, inputSize / 2, inputSize * 8);
		ComponentUtils.resize(arpeggioLabel, arpeggioCheckBox, inputSize, inputSize * 3, inputSize * 4, inputSize);
		ComponentUtils.resize(forceArpeggioInRSLabel, forceArpeggioInRSCheckBox, inputSize * 7, inputSize * 3,
				inputSize * 2, inputSize);

		recalculateSizesWithReposition(inputSize / 2, inputSize / 2);
	}
}
