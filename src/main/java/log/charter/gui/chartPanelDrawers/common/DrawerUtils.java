package log.charter.gui.chartPanelDrawers.common;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static log.charter.data.config.GraphicalConfig.chartMapHeightMultiplier;
import static log.charter.data.config.GraphicalConfig.chartTextHeight;
import static log.charter.data.config.GraphicalConfig.noteHeight;
import static log.charter.data.config.GraphicalConfig.timingHeight;
import static log.charter.util.Utils.getStringPosition;

import java.util.HashMap;
import java.util.Map;

import log.charter.data.ChartData;
import log.charter.data.config.values.InstrumentConfig;
import log.charter.gui.chartPanelDrawers.instruments.ShowlightsDrawer;
import log.charter.gui.chartPanelDrawers.instruments.guitar.GuitarDrawer;
import log.charter.services.editModes.EditMode;
import log.charter.services.editModes.EditMode.EditPlace;

public class DrawerUtils {
	private static record DrawerConstantsKey(EditMode editMode, boolean bass, int strings) {
	}

	public static class DrawerConstants {
		public final int beatTextY;
		public final int beatSizeTextY;
		public final int lyricLinesY;
		public final int sectionNamesY;
		public final int phraseNamesY;
		public final int eventNamesY;
		public final int toneChangeY;
		public final int fhpY;
		public final int lanesTop;
		public final int laneHeight;
		public final int lanesHeight;
		public final int lanesBottom;
		public final int timingY;
		public final int editAreaHeight;
		public final int tailHeight;
		public final int chartMapHeight;

		private DrawerConstants(final DrawerConstantsKey key) {
			beatTextY = chartTextHeight * 5 / 4;
			beatSizeTextY = beatTextY + chartTextHeight * 5 / 4;
			lyricLinesY = beatSizeTextY + chartTextHeight * 5 / 4;
			sectionNamesY = lyricLinesY + chartTextHeight * 5 / 2;
			phraseNamesY = sectionNamesY + chartTextHeight * 9 / 5;
			eventNamesY = phraseNamesY + chartTextHeight * 9 / 5;
			toneChangeY = eventNamesY + chartTextHeight * 9 / 5;
			fhpY = toneChangeY + chartTextHeight * 2;

			if (key.editMode == EditMode.SHOWLIGHTS) {
				lanesTop = lyricLinesY;
				laneHeight = noteHeight * 2;
				tailHeight = noteHeight;
				lanesHeight = laneHeight * 3;
				lanesBottom = lanesTop + lanesHeight;
				timingY = lanesBottom;
				editAreaHeight = timingY + timingHeight;

				chartMapHeight = chartMapHeightMultiplier * 10;
			} else if (key.editMode == EditMode.VOCALS) {

				lanesTop = lyricLinesY;
				laneHeight = noteHeight * 5;
				tailHeight = noteHeight;
				lanesHeight = laneHeight;
				lanesBottom = lanesTop + lanesHeight;
				timingY = lanesBottom;
				editAreaHeight = timingY + timingHeight;

				chartMapHeight = chartMapHeightMultiplier * 10;
			} else {
				lanesTop = fhpY + chartTextHeight * 3 / 2;
				laneHeight = (int) (noteHeight * (key.bass ? 2 : 1.5));
				tailHeight = getAsOdd(noteHeight * 3 / 4);
				lanesHeight = laneHeight * key.strings;
				lanesBottom = lanesTop + lanesHeight + chartTextHeight;
				timingY = lanesBottom + chartTextHeight * 9 / 5;
				editAreaHeight = timingY + timingHeight;

				chartMapHeight = 2 * chartMapHeightMultiplier + 1
						+ InstrumentConfig.maxStrings * chartMapHeightMultiplier;
			}
		}

		public int getLaneY(final int lane) {
			return lanesTop + (int) (laneHeight * (lane + 0.5));
		}

		public int yToString(double y, final int lanesNo) {
			if (y > lanesBottom) {
				y = lanesBottom;
			}
			if (y < lanesTop) {
				y = lanesTop;
			}

			final int lane = getStringPosition((int) ((y - lanesTop) / laneHeight), lanesNo);
			return max(0, min(lanesNo - 1, lane));
		}

		public boolean isInLanes(final int y) {
			return (y >= lanesTop) && (y <= lanesBottom);
		}

		public boolean isInTempos(final int y) {
			return (y >= beatTextY) && (y < lanesTop);
		}
	}

	private static final Map<DrawerConstantsKey, DrawerConstants> constantsCache = new HashMap<>();

	public static DrawerConstants constants(final EditMode mode, final boolean bass, final int strings) {
		final DrawerConstantsKey key = new DrawerConstantsKey(mode, bass, strings);
		if (!constantsCache.containsKey(key)) {
			constantsCache.put(key, new DrawerConstants(key));
		}

		return constantsCache.get(key);
	}

	public static DrawerConstants constants(final ChartData chartData, final EditPlace editPlace) {
		return constants(editPlace.editMode, chartData.arrangement(editPlace).isBass(), chartData.strings(editPlace));
	}

	public static DrawerConstants constants(final ChartData chartData) {
		return constants(chartData.defaultEditPlace().editMode, chartData.arrangement().isBass(), chartData.strings());
	}

	static {
		updateEditAreaSizes();
	}

	public static void updateEditAreaSizes() {
		constantsCache.clear();

		GuitarDrawer.reloadGraphics();
		ShowlightsDrawer.reloadGraphics();
	}

	public static int getAsOdd(final int x) {
		return x % 2 == 0 ? x + 1 : x;
	}

}
