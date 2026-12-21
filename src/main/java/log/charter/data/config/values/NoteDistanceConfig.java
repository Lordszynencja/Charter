package log.charter.data.config.values;

import static log.charter.data.config.Config.config;
import static log.charter.data.config.values.accessors.EnumValueAccessor.forEnum;
import static log.charter.data.config.values.accessors.IntValueAccessor.forInteger;

import log.charter.data.song.BeatsMap.DistanceType;

public class NoteDistanceConfig {
	public static DistanceType minSpaceType = DistanceType.NOTES;
	public static int minSpaceFactor = 32;
	public static DistanceType minLengthType = DistanceType.NOTES;
	public static int minLengthFactor = 8;

	public static void init(final String name) {
		config(name + ".minSpaceType",
				forEnum(DistanceType.class, v -> minSpaceType = v, () -> minSpaceType, minSpaceType));
		config(name + ".minSpaceFactor", forInteger(v -> minSpaceFactor = v, () -> minSpaceFactor, minSpaceFactor));
		config(name + ".minLengthType",
				forEnum(DistanceType.class, v -> minLengthType = v, () -> minLengthType, minLengthType));
		config(name + ".minLengthFactor", forInteger(v -> minLengthFactor = v, () -> minLengthFactor, minLengthFactor));
	}
}
