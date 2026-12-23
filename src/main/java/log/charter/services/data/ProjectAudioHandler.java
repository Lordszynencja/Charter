package log.charter.services.data;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import log.charter.data.ChartData;
import log.charter.data.config.Config;
import log.charter.data.config.Localization.Label;
import log.charter.data.config.values.AudioConfig;
import log.charter.data.song.Stem;
import log.charter.gui.CharterFrame;
import log.charter.gui.chartPanelDrawers.common.waveform.WaveFormDrawer;
import log.charter.gui.components.simple.LoadingDialog;
import log.charter.gui.components.tabs.AudioTab;
import log.charter.gui.components.utils.ComponentUtils;
import log.charter.io.Logger;
import log.charter.services.audio.AudioHandler;
import log.charter.services.data.files.SongFilesBackuper;
import log.charter.sound.SoundFileType;
import log.charter.sound.data.AudioData;
import log.charter.sound.data.AudioData.AudioReadingResult;
import log.charter.sound.data.AudioData.DifferentChannelAmountException;
import log.charter.sound.data.AudioData.DifferentSampleRateException;
import log.charter.sound.data.AudioData.DifferentSampleSizesException;
import log.charter.sound.utils.AudioGenerator;

public class ProjectAudioHandler {
	public static SoundFileType defaultWrittenFileType() {
		return !Config.baseAudioFormat.canBeWritten() ? SoundFileType.FLAC : Config.baseAudioFormat;
	}

	public static String defaultAudioFileName() {
		return "song." + defaultWrittenFileType().extension;
	}

	private AudioTab audioTab;
	private AudioHandler audioHandler;
	private ChartData chartData;
	private CharterFrame charterFrame;
	private WaveFormDrawer waveFormDrawer;

	private AudioData mainAudio = AudioGenerator.generateEmpty(0);
	private final List<AudioData> stems = new ArrayList<>();
	private int selectedStem = -1;

	public void importAudio(final File file) {
		final AudioReadingResult musicData = LoadingDialog.load(charterFrame, 1, dialog -> {
			dialog.setProgress(0, Label.LOADING_MUSIC_FILE);
			final AudioReadingResult result = AudioData.readFile(file);
			dialog.addProgress(Label.LOADING_DONE);

			return result;
		}, "Importing audio");

		if (musicData.data != null) {
			changeAudio(musicData.data);
		} else {
			ComponentUtils.showPopup(charterFrame, Label.COULDNT_LOAD_AUDIO, file.getPath(),
					musicData.exception.getLocalizedMessage());
		}
	}

	private AudioData addOffsetForAudio(final double offset, final AudioData audioData) {
		if (offset >= 0) {
			final AudioData silence = AudioGenerator.generateSilence(offset, audioData.format.getSampleRate(),
					audioData.format.getChannels(), audioData.format.getSampleSizeInBits() / 8);
			try {
				return silence.join(audioData);
			} catch (final DifferentSampleSizesException | DifferentChannelAmountException
					| DifferentSampleRateException e) {
				ComponentUtils.showPopup(charterFrame, Label.COULDNT_PAN_AUDIO, e.getLocalizedMessage());
				Logger.error("couldn't pan the stem", e);
				return audioData;
			}
		} else {
			return audioData.removeFromStart(-offset);
		}
	}

	public void addStemOffset(final int stemId, final double offset) {
		final Stem stem = chartData.songChart.stems.get(stemId);
		stem.offset += offset;

		final AudioData stemAudioData = stems.get(stemId);
		stems.set(stemId, addOffsetForAudio(offset, stemAudioData));
	}

	public void readStems() {
		stems.clear();

		final List<Stem> songStems = chartData.songChart.stems;

		LoadingDialog.doWithLoadingDialog(charterFrame, songStems.size(), dialog -> {
			for (int i = 0; i < songStems.size(); i++) {
				dialog.setProgress(i, Label.LOADING_STEM.format(i));
				final Stem stem = songStems.get(i);
				final AudioReadingResult stemAudioData = AudioData.readFile(new File(stem.getPath(chartData)));
				if (stemAudioData.data == null) {
					ComponentUtils.showPopup(charterFrame, Label.COULDNT_LOAD_AUDIO, stem.getPath(chartData),
							stemAudioData.exception.getLocalizedMessage());
					return;
				}

				stems.add(addOffsetForAudio(stem.offset, stemAudioData.data));
			}

			dialog.addProgress(Label.LOADING_DONE);

			audioTab.refreshStems();
		}, "Loading stems");
	}

	public void addStem(final AudioData audioData) {
		stems.add(audioData);
		audioTab.refreshStems();
	}

	public void removeStem(final int stem) {
		if (stem < 0 || stem >= stems.size()) {
			return;
		}

		stems.remove(stem);
		chartData.songChart.stems.remove(stem);

		final boolean removedPlayedAudio = stem == selectedStem;
		if (stem < selectedStem) {
			selectedStem--;
		} else if (stem == selectedStem) {
			selectedStem = -1;
		}

		if (audioHandler.isPlaying() && removedPlayedAudio) {
			audioHandler.playMusic();
		}
	}

	public int getSelectedStem() {
		return selectedStem;
	}

	public void selectStem(final int stem) {
		if (stem < 0 || stem >= chartData.songChart.stems.size()) {
			selectedStem = -1;
		} else {
			selectedStem = stem;
		}

		waveFormDrawer.recalculateMap();

		if (audioHandler.isPlaying()) {
			audioHandler.playMusic();
		}
	}

	public void changeStemsOffset(final double offsetChange) {
		chartData.songChart.mainAudioOffsetAdded += offsetChange;
		for (int i = 0; i < stems.size(); i++) {
			addStemOffset(i, offsetChange);
		}
	}

	private void saveAudio(final boolean force) {
		if (!force && chartData.songChart.musicFileName != null
				&& chartData.songChart.musicFileName.equals(defaultAudioFileName())) {
			return;
		}

		final File file = new File(chartData.path, defaultAudioFileName());
		if (file.exists()) {
			SongFilesBackuper.makeAudioBackup(file);
		}

		LoadingDialog.doWithLoadingDialog(charterFrame, 1, loadingDialog -> {
			defaultWrittenFileType().write(loadingDialog, mainAudio, file);
			chartData.songChart.musicFileName = file.getName();
		}, Label.SAVING_AUDIO.label());
	}

	public void changeAudio(final AudioData audio) {
		mainAudio = audio;
		waveFormDrawer.recalculateMap();
		saveAudio(true);
	}

	public void setAudio(final AudioData audio) {
		mainAudio = audio;
		waveFormDrawer.recalculateMap();
		saveAudio(false);
	}

	public AudioData getMainAudio() {
		return mainAudio;
	}

	public AudioData getAudio() {
		if (selectedStem >= 0 && selectedStem < stems.size()) {
			return stems.get(selectedStem);
		}

		return mainAudio;
	}

	public double getVolume() {
		if (selectedStem >= 0 && selectedStem < stems.size()) {
			return chartData.songChart.stems.get(selectedStem).volume;
		}

		return AudioConfig.volume;
	}

	public double getVolumeWithMute() {
		if (AudioConfig.volumeMute) {
			return 0;
		}

		if (selectedStem >= 0 && selectedStem < stems.size()) {
			return chartData.songChart.stems.get(selectedStem).volume;
		}

		return AudioConfig.volume;
	}

	public void setVolume(final double volume) {
		if (selectedStem >= 0 && selectedStem < stems.size()) {
			chartData.songChart.stems.get(selectedStem).volume = volume;
		} else {
			AudioConfig.volume = volume;
			Config.markChanged();
		}
	}

	public double audioStemLength(final int stem) {
		return stem < 0 || stem >= stems.size() ? 0 : stems.get(stem).msLength();
	}

	public double audioLengthMs() {
		return mainAudio.msLength();
	}

}
