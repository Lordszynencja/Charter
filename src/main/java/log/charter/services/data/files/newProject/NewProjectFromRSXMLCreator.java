package log.charter.services.data.files.newProject;

import static log.charter.gui.components.utils.ComponentUtils.showPopup;
import static log.charter.services.data.files.newProject.NewProjectService.generateDefaultChartFolderName;

import java.io.File;

import log.charter.data.ChartData;
import log.charter.data.config.Localization.Label;
import log.charter.data.config.values.PathsConfig;
import log.charter.data.song.SongChart;
import log.charter.gui.CharterFrame;
import log.charter.gui.components.simple.LoadingDialog;
import log.charter.io.rs.xml.RSXMLToSongChart;
import log.charter.io.rs.xml.song.SongArrangement;
import log.charter.io.rs.xml.song.SongArrangementXStreamHandler;
import log.charter.services.data.ChartTimeHandler;
import log.charter.services.data.files.SongFileHandler;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.ModeManager;
import log.charter.sound.data.AudioData;
import log.charter.sound.data.AudioData.AudioReadingResult;
import log.charter.util.FileChooseUtils;

public class NewProjectFromRSXMLCreator {
	private ChartData chartData;
	private CharterFrame charterFrame;
	private ChartTimeHandler chartTimeHandler;
	private ModeManager modeManager;
	private NewProjectService newProjectService;
	private SongFileHandler songFileHandler;

	private File chooseSongFile() {
		final String fileChooseDir = modeManager.getMode() == EditMode.EMPTY ? PathsConfig.songsPath : chartData.path;
		return FileChooseUtils.chooseMusicFile(charterFrame, fileChooseDir);
	}

	private AudioData loadMusicFile(final File songFile) {
		final LoadingDialog loadingDialog = new LoadingDialog(charterFrame, 1);
		loadingDialog.setProgress(0, Label.LOADING_MUSIC_FILE.label());
		final AudioReadingResult musicData = AudioData.readFile(songFile);
		if (musicData.data == null) {
			loadingDialog.dispose();
			showPopup(charterFrame, Label.MUSIC_FILE_COULDNT_BE_LOADED, musicData.exception.getLocalizedMessage());
			return null;
		}

		loadingDialog.dispose();
		return musicData.data;
	}

	private SongChart readSongArrangement(final File songFile, final File arrangementFile) {
		final LoadingDialog loadingDialog = new LoadingDialog(charterFrame, 1);
		loadingDialog.setProgress(0, Label.LOADING_ARRANGEMENTS.label());
		final SongArrangement songArrangement = SongArrangementXStreamHandler.readSong(arrangementFile);
		final SongChart songChart = RSXMLToSongChart.makeSongChartForArrangement(songFile.getName(), songArrangement);
		loadingDialog.dispose();

		return songChart;
	}

	public void createSongWithImportFromArrangementXML() {
		if (!songFileHandler.askToSaveChanged()) {
			return;
		}

		final File songFile = chooseSongFile();
		if (songFile == null) {
			return;
		}

		final AudioData musicData = loadMusicFile(songFile);
		if (musicData == null) {
			return;
		}

		final File arrangementFile = FileChooseUtils.chooseFile(charterFrame, songFile.getParent(),
				new String[] { ".xml" }, new String[] { Label.RS_ARRANGEMENT_FILE.label() });
		if (arrangementFile == null) {
			return;
		}

		final SongChart songChart = readSongArrangement(songFile, arrangementFile);
		if (songChart == null) {
			return;
		}

		final String defaultChartFolderName = generateDefaultChartFolderName(songFile.getName(), songChart.artistName(),
				songChart.title());
		final File projectFolder = newProjectService.chooseSongFolder(songFile.getParentFile(), defaultChartFolderName,
				arrangementFile.getParentFile());
		// null means the folder dialog was canceled
		if (projectFolder == null) {
			return;
		}

		newProjectService.setDataForNewProject(projectFolder, songChart, musicData);
		modeManager.setArrangement(0);
		chartTimeHandler.nextTime(0);
	}
}
