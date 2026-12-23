package log.charter.data.config.values;

import static log.charter.data.config.Config.config;
import static log.charter.data.config.Config.variables;
import static log.charter.data.config.values.accessors.BooleanValueAccessor.forBoolean;
import static log.charter.data.config.values.accessors.DoubleValueAccessor.forDouble;
import static log.charter.data.config.values.accessors.EnumValueAccessor.forEnum;
import static log.charter.data.config.values.accessors.IntValueAccessor.forInteger;
import static log.charter.data.config.values.accessors.StringValueAccessor.forString;

import log.charter.sound.system.AudioSystemType;

public class AudioConfig {
	public static AudioSystemType outSystem = AudioSystemType.DEFAULT;
	public static String outSystemName = null;
	public static int leftOutChannelId = 0;
	public static int rightOutChannelId = 1;

	public static AudioSystemType in0System = AudioSystemType.DEFAULT;
	public static String in0SystemName = null;
	public static int inChannel0Id = 0;

	public static AudioSystemType in1System = AudioSystemType.DEFAULT;
	public static String in1SystemName = null;
	public static int inChannel1Id = 1;

	public static int bufferSize = 2048;
	public static int bufferedMs = 50;
	public static int delay = 25;
	public static int midiDelay = 200;

	public static double volume = 1;
	public static boolean volumeMute = false;
	public static double sfxVolume = 1;
	public static boolean sfxVolumeMute = false;
	public static int balance = 0;

	public static void init(final String name) {
		config(name + ".outSystem", forEnum(AudioSystemType.class, v -> outSystem = v, () -> outSystem, outSystem));
		config(name + ".outSystemName", forString(v -> outSystemName = v, () -> outSystemName, outSystemName));
		config(name + ".leftOutChannelId",
				forInteger(v -> leftOutChannelId = v, () -> leftOutChannelId, leftOutChannelId));
		config(name + ".rightOutChannelId",
				forInteger(v -> rightOutChannelId = v, () -> rightOutChannelId, rightOutChannelId));

		config(name + ".in0System", forEnum(AudioSystemType.class, v -> in0System = v, () -> in0System, in0System));
		config(name + ".in0SystemName", forString(v -> in0SystemName = v, () -> in0SystemName, in0SystemName));
		config(name + ".inChannel0Id", forInteger(v -> inChannel0Id = v, () -> inChannel0Id, inChannel0Id));

		config(name + ".in1System", forEnum(AudioSystemType.class, v -> in1System = v, () -> in1System, in1System));
		config(name + ".in1SystemName", forString(v -> in1SystemName = v, () -> in1SystemName, in1SystemName));
		config(name + ".inChannel1Id", forInteger(v -> inChannel1Id = v, () -> inChannel1Id, inChannel1Id));

		config(name + ".bufferSize", forInteger(v -> bufferSize = v, () -> bufferSize, bufferSize));
		config(name + ".bufferedMs", forInteger(v -> bufferedMs = v, () -> bufferedMs, bufferedMs));
		config(name + ".delay", forInteger(v -> delay = v, () -> delay, delay));
		config(name + ".midiDelay", forInteger(v -> midiDelay = v, () -> midiDelay, midiDelay));

		variables(name + ".volume", forDouble(v -> volume = v, () -> volume, volume));
		variables(name + ".volumeMute", forBoolean(v -> volumeMute = v, () -> volumeMute, volumeMute));
		variables(name + ".sfxVolume", forDouble(v -> sfxVolume = v, () -> sfxVolume, sfxVolume));
		variables(name + ".sfxVolumeMute", forBoolean(v -> sfxVolumeMute = v, () -> sfxVolumeMute, sfxVolumeMute));
		variables(name + ".balance", forInteger(v -> balance = v, () -> balance, balance));
	}

	public static double getSfxVolumeWithMute() {
		return sfxVolumeMute ? 0 : sfxVolume;
	}

}
