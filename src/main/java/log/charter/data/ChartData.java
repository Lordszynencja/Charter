package log.charter.data;

import static log.charter.services.data.files.SongFileHandler.defaultProjectFileName;

import java.io.File;
import java.util.List;
import java.util.Map;

import log.charter.data.config.Config;
import log.charter.data.config.values.PathsConfig;
import log.charter.data.song.Arrangement;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.ChordTemplate;
import log.charter.data.song.EventPoint;
import log.charter.data.song.FHP;
import log.charter.data.song.HandShape;
import log.charter.data.song.Level;
import log.charter.data.song.Phrase;
import log.charter.data.song.Showlight;
import log.charter.data.song.SongChart;
import log.charter.data.song.ToneChange;
import log.charter.data.song.notes.ChordOrNote;
import log.charter.data.song.vocals.VocalPath;
import log.charter.data.undoSystem.UndoSystem;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.simple.ChartMap;
import log.charter.gui.menuHandlers.CharterMenuBar;
import log.charter.services.data.selection.SelectionManager;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;
import log.charter.services.editModes.ModeManager;

public class ChartData {
	public String path = PathsConfig.lastDir();
	public String projectFileName = defaultProjectFileName;
	public boolean isEmpty = true;
	public SongChart songChart = new SongChart();

	public int currentArrangement = 0;
	public int currentLevel = 0;
	public int currentVocals = 0;

	private CharterFrame charterFrame;
	private CharterMenuBar charterMenuBar;
	private ChartMap chartMap;
	private ModeManager modeManager;
	private SelectionManager selectionManager;
	private UndoSystem undoSystem;

	public void setNewSong(final File songFolder, final SongChart song, final String projectFileName) {
		setSong(songFolder.getAbsolutePath(), song, projectFileName, EditMode.TEMPO_MAP, 0, 0);
	}

	public void setSong(final String dir, final SongChart song, final String projectFileName, final EditMode editMode,
			final int arrangement, final int level) {
		currentArrangement = arrangement;
		isEmpty = false;

		songChart = song;

		selectionManager.clear();
		currentLevel = level;
		modeManager.setMode(editMode);

		path = dir;
		this.projectFileName = projectFileName;
		PathsConfig.lastPath(path, projectFileName);
		Config.markChanged();

		charterMenuBar.refreshMenus();
		charterFrame.updateSizes();
		chartMap.redraw();

		selectionManager.clear();
		undoSystem.clear();
	}

	public ImmutableBeatsMap beats() {
		return songChart.beatsMap.immutable;
	}

	public EditPlace defaultEditPlace() {
		return new EditPlace(modeManager.getMode(), currentArrangement, currentLevel, currentVocals);
	}

	public int strings(final EditPlace editPlace) {
		return arrangement(editPlace).tuning.strings();
	}

	public int strings() {
		return strings(defaultEditPlace());
	}

	public List<Showlight> showlights() {
		return songChart.showlights();
	}

	public List<Showlight> showlightsFog() {
		return songChart.showlightsFog();
	}

	public List<Showlight> showlightsBeam() {
		return songChart.showlightsBeam();
	}

	public List<Showlight> showlightsLaser() {
		return songChart.showlightsLaser();
	}

	public VocalPath vocals(final EditPlace editPlace) {
		if (songChart == null || editPlace.vocalsId < 0 || editPlace.vocalsId >= songChart.vocalPaths.size()) {
			return new VocalPath();
		}
		if (editPlace.editMode == EditMode.VOCALS) {
			return songChart.vocalPaths.get(editPlace.vocalsId);
		}

		return songChart.vocalPaths.get(currentVocals);
	}

	public VocalPath vocals() {
		return vocals(defaultEditPlace());
	}

	public void addVocals(final VocalPath newVocals) {
		songChart.vocalPaths.add(newVocals);
		currentVocals = songChart.vocalPaths.size() - 1;
	}

	public Arrangement arrangement(final EditPlace editPlace) {
		if (songChart == null || editPlace.arrangementId < 0
				|| editPlace.arrangementId >= songChart.arrangements.size()) {
			return Arrangement.dummy;
		}
		if (editPlace.editMode == EditMode.GUITAR) {
			return songChart.arrangements.get(editPlace.arrangementId);
		}

		return songChart.arrangements.get(currentArrangement);
	}

	public Arrangement arrangement() {
		return arrangement(defaultEditPlace());
	}

	public String arrangementName(final EditPlace editPlace) {
		return arrangement(editPlace).getTypeNameLabel(currentArrangement);
	}

	public String vocalPathName(final EditPlace editPlace) {
		return vocals(editPlace).getName(currentVocals);
	}

	public Map<String, Phrase> phrases(final EditPlace editPlace) {
		return arrangement(editPlace).phrases;
	}

	public Map<String, Phrase> phrases() {
		return phrases(defaultEditPlace());
	}

	public List<EventPoint> eventPoints(final EditPlace editPlace) {
		return arrangement(editPlace).eventPoints;
	}

	public List<ToneChange> toneChanges(final EditPlace editPlace) {
		return arrangement(editPlace).toneChanges;
	}

	public List<ToneChange> toneChanges() {
		return toneChanges(defaultEditPlace());
	}

	public List<ChordTemplate> chordTemplates(final EditPlace editPlace) {
		return arrangement(editPlace).chordTemplates;
	}

	public List<ChordTemplate> chordTemplates() {
		return chordTemplates(defaultEditPlace());
	}

	public Level level(final EditPlace editPlace) {
		return arrangement(editPlace).getLevel(editPlace.levelId);
	}

	public List<FHP> fhps(final EditPlace editPlace) {
		return level(editPlace).fhps;
	}

	public List<ChordOrNote> sounds(final EditPlace editPlace) {
		return level(editPlace).sounds;
	}

	public List<ChordOrNote> sounds() {
		return sounds(defaultEditPlace());
	}

	public List<HandShape> handShapes(final EditPlace editPlace) {
		return level(editPlace).handShapes;
	}

	public List<HandShape> handShapes() {
		return handShapes(defaultEditPlace());
	}
}
