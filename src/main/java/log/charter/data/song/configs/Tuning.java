package log.charter.data.song.configs;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static log.charter.util.SoundUtils.soundToFullName;
import static log.charter.util.SoundUtils.soundToSimpleName;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamConverter;

import log.charter.data.config.values.InstrumentConfig;
import log.charter.io.rsc.xml.converters.TuningConverter;

@XStreamAlias("tuning")
@XStreamConverter(TuningConverter.class)
public class Tuning {
	private static final int[] standardStringDistances = { -15, -10, -5, 0, 5, 10, 15, 19, 24 };
	private static final int fullTuningSize = standardStringDistances.length;
	private static final int distanceFromC0 = 28;
	private static final int bassDistanceFromC0 = 16;

	public static int getDistanceFromC0(final boolean bass) {
		return bass ? bassDistanceFromC0 : distanceFromC0;
	}

	public static int getStringDistance(final int string, final int strings) {
		final int offset = standardStringDistances.length - min(InstrumentConfig.maxPossibleStrings, max(6, strings));
		return standardStringDistances[string + offset];
	}

	public static int getStringDistanceFromC0(final int string, final int strings, final boolean bass) {
		return getStringDistance(string, strings) + getDistanceFromC0(bass);
	}

	private static int[] getFullTuning(final int[] tuning) {
		final int[] fullTuning = new int[fullTuningSize];
		for (int i = 0; i < fullTuningSize; i++) {
			fullTuning[i] = tuning[tuning.length - 1];
		}

		if (tuning.length > fullTuningSize) {
			System.arraycopy(tuning, tuning.length - fullTuningSize, fullTuning, 0, fullTuningSize);
		} else {
			final int offset = fullTuningSize - max(6, tuning.length);
			System.arraycopy(tuning, 0, fullTuning, offset, tuning.length);
		}

		return fullTuning;
	}

	private static int[] getTuningValues(final int[] tuning, final int strings) {
		final int[] fullTuning = getFullTuning(tuning);
		final int offset = fullTuningSize - max(6, strings);
		if (offset >= 0) {
			return Arrays.copyOfRange(fullTuning, offset, offset + strings);
		}

		final int[] newTuning = new int[strings];
		for (int i = 0; i < -offset; i++) {
			newTuning[i] = tuning[tuning.length - 1];
		}
		System.arraycopy(fullTuning, 0, newTuning, -offset, fullTuningSize);

		return newTuning;
	}

	public enum TuningType {
		// guitar, 4 strings bass
		HIGH_F_SHARP_STANDARD("high F# standard", new int[] { 2, 2, 2, 2, 2, 2, 2, 2, 2 }), //
		HIGH_F_STANDARD("high F standard", new int[] { 1, 1, 1, 1, 1, 1, 1, 1, 1 }), //
		E_STANDARD("E standard", new int[] { 0, 0, 0, 0, 0, 0, 0, 0, 0 }), //
		E_DROP_D("E drop D", new int[] { 0, 0, 0, -2, 0, 0, 0, 0, 0 }), //
		E_DROP_C("E drop C", new int[] { 0, 0, 0, -4, 0, 0, 0, 0, 0 }), //
		E_FLAT_STANDARD("Eb standard", new int[] { -1, -1, -1, -1, -1, -1, -1, -1, -1 }), //
		E_FLAT_DROP_D_FLAT("Eb drop Db", new int[] { -1, -1, -1, -3, -1, -1, -1, -1, -1 }), //
		D_STANDARD("D standard", new int[] { -2, -2, -2, -2, -2, -2, -2, -2, -2 }), //
		D_DROP_C("D drop C", new int[] { -2, -2, -2, -4, -2, -2, -2, -2, -2 }), //
		D_FLAT_STANDARD("Db standard", new int[] { -3, -3, -3, -3, -3, -3, -3, -3, -3 }), //
		D_FLAT_DROP_B("Db drop B", new int[] { -3, -3, -3, -5, -3, -3, -3, -3, -3 }), //
		C_STANDARD("C standard", new int[] { -4, -4, -4, -4, -4, -4, -4, -4, -4 }), //
		C_DROP_B_FLAT("C drop Bb", new int[] { -4, -4, -4, -6, -4, -4, -4, -4, -4 }), //
		B_STANDARD("B standard", new int[] { -5, -5, -5, -5, -5, -5, -5, -5, -5 }), //
		B_DROP_A("B drop A", new int[] { -5, -5, -5, -7, -5, -5, -5, -5, -5 }), //
		B_FLAT_STANDARD("Bb standard", new int[] { -6, -6, -6, -6, -6, -6, -6, -6, -6 }), //
		B_FLAT_DROP_A_FLAT("Bb drop Ab", new int[] { -6, -6, -6, -8, -6, -6, -6, -6, -6 }), //
		A_STANDARD("A standard", new int[] { -7, -7, -7, -7, -7, -7, -7, -7, -7 }), //
		A_DROP_G("A drop G", new int[] { -7, -7, -7, -9, -7, -7, -7, -7, -7 }), //
		A_FLAT_STANDARD("Ab standard", new int[] { -8, -8, -8, -8, -8, -8, -8, -8, -8 }), //
		G_STANDARD("G standard", new int[] { -9, -9, -9, -9, -9, -9, -9, -9, -9 }), //
		G_FLAT_STANDARD("Gb standard", new int[] { -10, -10, -10, -10, -10, -10, -10, -10, -10 }), //
		LOW_F_STANDARD("Low F standard", new int[] { -11, -11, -11, -11, -11, -11, -11, -11, -11 }), //
		OPEN_D("Open D", new int[] { -2, -2, -2, -2, 0, 0, -1, -2, -2 }), //
		OPEN_E("Open E", new int[] { 0, 0, 0, 0, 2, 2, 1, 0, 0 }), //
		OPEN_G("Open G", new int[] { -2, -2, -2, -2, -2, 0, 0, 0, -2 }), //
		OPEN_A("Open A", new int[] { 0, 0, 0, 0, 0, 2, 2, 2, 0 }), //
		DADGAD("DADGAD", new int[] { -2, -2, -2, -2, 0, 0, 0, -2, -2 }), //

		// 5+ strings bass
		B_STANDARD_BASS_ER("B standard", new int[] { -5, -5, -5, -5, -5, -5, -5, -4, -4 }), //
		B_DROP_A_BASS_ER("B drop A", new int[] { -7, -7, -7, -7, -5, -5, -5, -4, -4 }), //
		B_FLAT_STANDARD_BASS_ER("Bb standard", new int[] { -6, -6, -6, -6, -6, -6, -6, -5, -5 }), //
		B_FLAT_DROP_A_FLAT_BASS_ER("Bb drop Ab", new int[] { -8, -8, -8, -8, -6, -6, -6, -5, -5 }), //
		A_STANDARD_BASS_ER("A standard", new int[] { -7, -7, -7, -7, -7, -7, -7, -6, -6 }), //
		A_DROP_G_BASS_ER("A drop G", new int[] { -9, -9, -9, -9, -7, -7, -7, -6, -6 }), //
		A_FLAT_STANDARD_BASS_ER("Ab standard", new int[] { -8, -8, -8, -8, -8, -8, -8, -7, -7 }), //
		A_FLAT_DROP_G_FLAT_BASS_ER("Ab drop Gb", new int[] { -10, -10, -10, -10, -8, -8, -8, -7, -7 }), //
		G_STANDARD_BASS_ER("G standard", new int[] { -9, -9, -9, -9, -9, -9, -9, -8, -8 }), //
		G_DROP_F_BASS_ER("G drop F", new int[] { -11, -11, -11, -11, -9, -9, -9, -8, -8 }), //
		G_FLAT_STANDARD_BASS_ER("Gb standard", new int[] { -10, -10, -10, -10, -10, -10, -10, -9, -9 }), //
		G_FLAT_DROP_E_BASS_ER("Gb drop E", new int[] { -12, -12, -12, -12, -10, -10, -10, -9, -9 }), //
		F_STANDARD_BASS_ER("F standard", new int[] { -11, -11, -11, -11, -11, -11, -11, -10, -10 }), //

		CUSTOM("Custom", new int[] { 0, 0, 0, 0, 0, 0, 0, 0, 0 });

		public static final TuningType[] guitar6Tunings = { //
				E_STANDARD, E_DROP_D, E_DROP_C, //
				E_FLAT_STANDARD, E_FLAT_DROP_D_FLAT, //
				D_STANDARD, D_DROP_C, //
				D_FLAT_STANDARD, D_FLAT_DROP_B, //
				C_STANDARD, C_DROP_B_FLAT, //
				B_STANDARD, B_DROP_A, //
				B_FLAT_STANDARD, B_FLAT_DROP_A_FLAT, //
				A_STANDARD, A_DROP_G, //
				A_FLAT_STANDARD, //
				G_STANDARD, //
				G_FLAT_STANDARD, //
				LOW_F_STANDARD, //
				HIGH_F_STANDARD, //
				HIGH_F_SHARP_STANDARD, //
				OPEN_D, //
				OPEN_E, //
				OPEN_G, //
				OPEN_A, //
				DADGAD, //
				CUSTOM };
		public static final TuningType[] guitar7PlusTunings = { //
				E_STANDARD, E_DROP_D, E_DROP_C, //
				E_FLAT_STANDARD, E_FLAT_DROP_D_FLAT, //
				D_STANDARD, D_DROP_C, //
				D_FLAT_STANDARD, D_FLAT_DROP_B, //
				C_STANDARD, C_DROP_B_FLAT, //
				B_STANDARD, B_DROP_A, //
				B_FLAT_STANDARD, B_FLAT_DROP_A_FLAT, //
				A_STANDARD, A_DROP_G, //
				A_FLAT_STANDARD, //
				G_STANDARD, //
				G_FLAT_STANDARD, //
				LOW_F_STANDARD, //
				CUSTOM };
		public static final TuningType[] bass4Tunings = { //
				E_STANDARD, E_DROP_D, E_DROP_C, //
				E_FLAT_STANDARD, E_FLAT_DROP_D_FLAT, //
				D_STANDARD, D_DROP_C, //
				D_FLAT_STANDARD, D_FLAT_DROP_B, //
				C_STANDARD, C_DROP_B_FLAT, //
				B_STANDARD, B_DROP_A, //
				B_FLAT_STANDARD, B_FLAT_DROP_A_FLAT, //
				A_STANDARD, A_DROP_G, //
				A_FLAT_STANDARD, //
				G_STANDARD, //
				G_FLAT_STANDARD, //
				LOW_F_STANDARD, //
				HIGH_F_STANDARD, //
				HIGH_F_SHARP_STANDARD, //
				OPEN_D, //
				OPEN_E, //
				OPEN_G, //
				OPEN_A, //
				DADGAD, //
				CUSTOM };
		public static final TuningType[] bass5PlusTunings = { //
				B_STANDARD_BASS_ER, B_DROP_A_BASS_ER, //
				B_FLAT_STANDARD_BASS_ER, B_FLAT_DROP_A_FLAT_BASS_ER, //
				A_STANDARD_BASS_ER, A_DROP_G_BASS_ER, //
				A_FLAT_STANDARD_BASS_ER, A_FLAT_DROP_G_FLAT_BASS_ER, //
				G_STANDARD_BASS_ER, G_DROP_F_BASS_ER, //
				G_FLAT_STANDARD_BASS_ER, G_FLAT_DROP_E_BASS_ER, //
				F_STANDARD_BASS_ER, //
				CUSTOM };

		public static TuningType[] getTuningTypesAvailable(final boolean bass, final int strings) {
			if (bass) {
				return strings == 4 ? TuningType.bass4Tunings : TuningType.bass5PlusTunings;
			}

			return strings == 6 ? TuningType.guitar6Tunings : TuningType.guitar7PlusTunings;
		}

		public static TuningType fromTuning(final int[] tuning, final TuningType[] availableTypes) {
			for (final TuningType type : availableTypes) {
				if (type.equalsTo(tuning)) {
					return type;
				}
			}

			return CUSTOM;
		}

		public final String name;
		public final int[] tuning;

		private TuningType(final String name, final int[] tuning) {
			this.name = name;
			this.tuning = tuning;
		}

		public String nameWithValues(final int strings) {
			final int baseValue = tuning[0];
			boolean singleValue = true;
			for (int i = 0; i < tuning.length; i++) {
				if (tuning[i] != baseValue) {
					singleValue = false;
				}
			}
			if (singleValue) {
				return name + " (" + baseValue + ")";
			}

			final List<String> values = new ArrayList<>();
			for (final int tuningValue : getTuningValues(tuning, strings)) {
				values.add(tuningValue + "");
			}
			return name + " (" + String.join(",", values) + ")";
		}

		public boolean equalsTo(final int[] tuning) {
			final int startFromString = tuning.length > 6 ? 9 - tuning.length : 3;
			for (int i = 0; i < tuning.length; i++) {
				if (this.tuning[startFromString + i] != tuning[i]) {
					return false;
				}
			}

			return true;
		}
	}

	public TuningType tuningType = TuningType.E_STANDARD;
	private int strings = 6;
	private int[] tuning = new int[strings];

	public int strings() {
		return strings;
	}

	public void strings(final int newStrings) {
		if (tuningType == TuningType.CUSTOM) {
			tuning = getTuningValues(tuning, newStrings);
		}

		strings = newStrings;
	}

	public Tuning() {
	}

	public Tuning(final TuningType tuningType, final int strings) {
		this.tuningType = tuningType;
		this.strings = strings;
		tuning = getTuningValues(tuningType.tuning, strings);
	}

	public Tuning(final TuningType tuningType, final int strings, final int[] tuning) {
		this.tuningType = tuningType;
		this.strings = strings;
		this.tuning = getTuningValues(tuning, strings);
	}

	public Tuning(final Tuning other) {
		tuningType = other.tuningType;
		strings = other.strings;
		tuning = getTuningValues(other.tuning, strings);
	}

	public int[] getTuningRaw() {
		return tuning;
	}

	public int[] getTuning(final int strings) {
		return getTuningValues(tuningType == TuningType.CUSTOM ? tuning : tuningType.tuning, strings);
	}

	public int[] getTuning() {
		return getTuning(strings);
	}

	public void changeTuning(final int string, final int tuningValue, final TuningType[] availableTypes) {
		tuning[string] = tuningValue;
		tuningType = TuningType.fromTuning(getTuningValues(tuning, strings), availableTypes);
	}

	public int getStringOffset(final int string) {
		final int[] tuning = getTuning();
		if (string < 0 || string >= tuning.length) {
			return 0;
		}

		return getStringDistance(string, strings) + tuning[string];
	}

	public int getStringsDifference(final int stringA, final int stringB) {
		return getStringOffset(stringA) - getStringOffset(stringB);
	}

	public String[] getStringNames(final boolean withScaleNumber, final boolean bass) {
		final String[] stringSoundNames = new String[strings];
		final int[] tuning = getTuning();

		for (int string = 0; string < strings; string++) {
			final int distanceFromC0 = getStringDistanceFromC0(string, strings, bass) + tuning[string];
			stringSoundNames[string] = withScaleNumber ? soundToFullName(distanceFromC0, false)
					: soundToSimpleName(distanceFromC0, false);
		}

		return stringSoundNames;
	}

	public String getFullName(final String format, final boolean bass) {
		final String[] stringSoundNames = getStringNames(true, bass);
		return format.formatted(tuningType.name, String.join(" ", stringSoundNames));
	}
}
