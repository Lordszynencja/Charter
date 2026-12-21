package log.charter.data.config;

import static java.util.Arrays.asList;
import static log.charter.data.config.values.accessors.BooleanValueAccessor.forBoolean;
import static log.charter.data.config.values.accessors.EnumValueAccessor.forEnum;
import static log.charter.data.config.values.accessors.IntValueAccessor.forInteger;
import static log.charter.data.config.values.accessors.StringValueAccessor.forString;
import static log.charter.io.Logger.error;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import log.charter.data.config.values.AudioConfig;
import log.charter.data.config.values.DebugConfig;
import log.charter.data.config.values.GPConfig;
import log.charter.data.config.values.GridConfig;
import log.charter.data.config.values.InstrumentConfig;
import log.charter.data.config.values.NoteDistanceConfig;
import log.charter.data.config.values.PassFiltersConfig;
import log.charter.data.config.values.PathsConfig;
import log.charter.data.config.values.SecretsConfig;
import log.charter.data.config.values.WindowStateConfig;
import log.charter.data.config.values.accessors.ValueAccessor;
import log.charter.sound.SoundFileType;
import log.charter.sound.system.SoundSystem;
import log.charter.util.RW;
import log.charter.util.Utils;

public class Config {
	public static String language = "English";
	public static boolean defaultEofShortcuts = false;

	public static SoundFileType baseAudioFormat = SoundFileType.WAV;

	public static boolean showTempoInsteadOfBPM = false;
	public static boolean showChordIds = true;
	public static int backupDelay = 600;
	public static int zoomLvl = 100;
	public static int stretchedMusicSpeed = 100;
	public static boolean selectNotesByTails = false;
	public static boolean showNoteNames = false;

	private static boolean changed = false;

	private static class ValueAccessorsHolder {
		private final String path;
		private final Map<String, ValueAccessor> valueAccessors = new HashMap<>();

		public ValueAccessorsHolder(final String path) {
			this.path = path;
		}

		private void addAccessor(final String label, final ValueAccessor valueAccessor) {
			if (valueAccessors.containsKey(label)) {
				throw new IllegalArgumentException("Doubled config label " + label);
			}

			valueAccessors.put(label, valueAccessor);
		}

		public void readFile() {
			for (final Entry<String, String> configVal : RW.readConfig(path, false).entrySet()) {
				try {
					final ValueAccessor valueAccessor = valueAccessors.get(configVal.getKey());
					if (valueAccessor == null) {
						continue;
					}

					valueAccessor.set(configVal.getValue());
				} catch (final Throwable t) {
					error("wrong config line " + configVal.getKey() + "=" + configVal.getValue(), t);
				}
			}
		}

		private void saveFile() {
			final Map<String, String> config = new HashMap<>();
			valueAccessors.forEach((name, accessor) -> accessor.saveTo(config, name));

			new File(path).getParentFile().mkdirs();
			RW.writeConfig(path, config);
		}
	}

	private static final ValueAccessorsHolder config = new ValueAccessorsHolder(Utils.defaultConfigDir + "config.ini") {
		@Override
		public void readFile() {
			final Map<String, ValueAccessor> allAccessors = getJoined();

			for (final Entry<String, String> configVal : RW.readConfig(super.path, false).entrySet()) {
				try {
					final ValueAccessor valueAccessor = allAccessors.get(configVal.getKey());
					if (valueAccessor == null) {
						continue;
					}

					valueAccessor.set(configVal.getValue());
				} catch (final Throwable t) {
					error("wrong config line " + configVal.getKey() + "=" + configVal.getValue(), t);
				}
			}
		}
	};
	private static final ValueAccessorsHolder debug = new ValueAccessorsHolder(Utils.defaultConfigDir + "debug.ini");
	private static final ValueAccessorsHolder variables = new ValueAccessorsHolder(
			Utils.defaultConfigDir + "variables.ini");

	private static final List<ValueAccessorsHolder> accessorHolders = asList(config, debug, variables);

	public static void config(final String label, final ValueAccessor valueAccessor) {
		config.addAccessor(label, valueAccessor);
	}

	public static void debug(final String label, final ValueAccessor valueAccessor) {
		debug.addAccessor(label, valueAccessor);
	}

	public static void variables(final String label, final ValueAccessor valueAccessor) {
		variables.addAccessor(label, valueAccessor);
	}

	private static Map<String, ValueAccessor> getJoined() {
		final Map<String, ValueAccessor> valueAccessors = new HashMap<>();
		for (final ValueAccessorsHolder accessorHolder : accessorHolders) {
			valueAccessors.putAll(accessorHolder.valueAccessors);
		}

		return valueAccessors;
	}

	static {
		// current variables
		config("language", forString(v -> language = v, () -> language, language));

		config("baseAudioFormat",
				forEnum(SoundFileType.class, v -> baseAudioFormat = v, () -> baseAudioFormat, baseAudioFormat));
		config("showTempoInsteadOfBPM",
				forBoolean(v -> showTempoInsteadOfBPM = v, () -> showTempoInsteadOfBPM, showTempoInsteadOfBPM));
		config("showChordIds", forBoolean(v -> showChordIds = v, () -> showChordIds, showChordIds));
		config("backupDelay", forInteger(v -> backupDelay = v, () -> backupDelay, backupDelay));

		variables("zoomLvl", forInteger(v -> zoomLvl = v, () -> zoomLvl, zoomLvl));
		variables("stretchedMusicSpeed",
				forInteger(v -> stretchedMusicSpeed = v, () -> stretchedMusicSpeed, stretchedMusicSpeed));

		config("selectNotesByTails",
				forBoolean(v -> selectNotesByTails = v, () -> selectNotesByTails, selectNotesByTails));
		variables("showNoteNames", forBoolean(v -> showNoteNames = v, () -> showNoteNames, showNoteNames));

		AudioConfig.init("audio");
		DebugConfig.init("debug");
		GPConfig.init("gp");
		GridConfig.init("grid");
		InstrumentConfig.init("instrument");
		NoteDistanceConfig.init("noteDistance");
		PassFiltersConfig.init("passFilters");
		PathsConfig.init("paths");
		SecretsConfig.init("secrets");
		WindowStateConfig.init("windowState");
	}

	public static void init() {
		accessorHolders.forEach(ValueAccessorsHolder::readFile);

		markChanged();
		save();

		Localization.init();
		SoundSystem.setCurrentSoundSystem();
	}

	public static void save() {
		if (!changed) {
			return;
		}

		accessorHolders.forEach(ValueAccessorsHolder::saveFile);

		changed = false;
	}

	public static void markChanged() {
		changed = true;
	}
}
