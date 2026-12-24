package log.charter.data.config;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import log.charter.gui.chartPanelDrawers.drawableShapes.QualitySettingsFor2D;
import log.charter.gui.menuHandlers.CharterMenuBar;
import log.charter.util.RW;

public class Localization {
	public enum Label {
		ACCENT("Accent"), //
		ADD_AUDIO_STEM("Add audio stem"), //
		ADD_BEATS_AMOUNT("Add this many beats:"), //
		ADD_BEATS_AT_THE_START("Add beats at the start, without moving the audio"), //
		ADD_BEATS_PANE("Add beats"), //
		ADD_GRID_TRIPLET("Add grid triplet"), //
		ADD_LEVEL("Add level"), //
		ADD_SILENCE_AT_THE_END("Add silence at the end"), //
		ADD_SILENCE_IN_THE_BEGINNING("Add silence in the beginning"), //
		ADVANCED_AUDIO_TEMPO_MAP_EDITS("Advanced audio/tempo map edits"), //
		APRIL_FOOLS_ENABLED("April fools"), //
		ARPEGGIO("Arpeggio"), //
		ARRANGEMENT_ID_NAME("Arrangement %d, %s:"), //
		ARRANGEMENT_IMPORT_OPTIONS("Arrangement import options"), //
		ARRANGEMENT_MENU("Arrangement"), //
		ARRANGEMENT_MENU_TEMPO_MAP("Tempo map"), //
		ARRANGEMENT_MENU_SHOWLIGHTS("Showlights"), //
		ARRANGEMENT_MENU_VOCALS("Vocal path"), //
		ARRANGEMENT_NEXT("Next arrangement"), //
		ARRANGEMENT_PREVIOUS("Previous arrangement"), //
		ARRANGEMENT_OPTIONS("Arrangement options"), //
		ARRANGEMENT_SKIP_ARRANGEMENT("Skip arrangement"), //
		ARRANGEMENT_SUBTYPE_ALTERNATE("Alternate"), //
		ARRANGEMENT_SUBTYPE_BONUS("Bonus"), //
		ARRANGEMENT_SUBTYPE_MAIN("Main"), //
		ARRANGEMENT_TO_EXISTING_ARRANGEMENT("To arrangement %d, %s"), //
		ARRANGEMENT_TO_NEW_ARRANGEMENT("To new arrangement"), //
		ARRANGEMENT_TYPE_BASS("Bass"), //
		ARRANGEMENT_TYPE_COMBO("Combo"), //
		ARRANGEMENT_TYPE_LEAD("Lead"), //
		ARRANGEMENT_TYPE_RHYTHM("Rhythm"), //
		AUDIO_OUTPUT("Audio output"), //
		AUDIO_OUTPUT_L_ID("Left output channel id"), //
		AUDIO_OUTPUT_R_ID("Right output channel id"), //
		AUDIO("Audio"), //
		AUDIO_STEM_NAME("Audio stem name:"), //
		AUDIO_STEM_NAME_CANT_BE_EMPTY("Audio stem name can't be empty"), //
		AUDIO_STEM_SETTINGS("Audio stem settings"), //
		AUDIO_STEMS("Audio stems"), //
		BACKUP_DELAY_S("Backup delay (s)"), //
		BALANCE("Balance"), //
		BAND_PASS("Band"), //
		BAND_PASS_SETTINGS("Band pass settings"), //
		BAND_PASS_TOOLTIP(
				"<html>Band pass filter filters out frequencies not in specified range<br/>Right click for settings</html>"), //
		BASE_AUDIO_FORMAT("Base audio format"), //
		BEAT_ADD("Add beat"), //
		BEAT_REMOVE("Remove beat"), //
		BOOKMARK_0("Bookmark 0"), //
		BOOKMARK_1("Bookmark 1"), //
		BOOKMARK_2("Bookmark 2"), //
		BOOKMARK_3("Bookmark 3"), //
		BOOKMARK_4("Bookmark 4"), //
		BOOKMARK_5("Bookmark 5"), //
		BOOKMARK_6("Bookmark 6"), //
		BOOKMARK_7("Bookmark 7"), //
		BOOKMARK_8("Bookmark 8"), //
		BOOKMARK_9("Bookmark 9"), //
		BOOKMARKS_MENU("Bookmarks"), //
		BPM_DOUBLE("Double BPM"), //
		BPM_HALVE("Halve BPM"), //
		BUFFER_SIZE_MS("Audio buffer size to fill (ms)"), //
		BUTTON_CANCEL("Cancel"), //
		BUTTON_SAVE("Save"), //
		CANT_DROP_WITHOUT_PROJECT("Can't import file without project open"), //
		CENTS("%s cents"), //
		CHANGE_AUDIO("Change audio"), //
		CHANGE_GRID("Change grid"), //
		CHANGE_LENGTH("Change length"), //
		CHANGE_LENGTH_BY_SECONDS("Change length by this many seconds:"), //
		CHANGE_SONG_PITCH("Change song pitch"), //
		CHANGE_TO_POWER_CHORD_BIG("Change to big power chord"), //
		CHANGE_TO_POWER_CHORD_SMALL("Change to small power chord"), //
		CHART_LOCK_TOOLTIP(
				"<html>Locks the chart, stopping you from moving any items on it (toggled with Scroll Lock)<br/>Items can still be added and removed</html>"), //
		CHART_TEXT_HEIGHT("Chart text height"), //
		CHARTER_WIKI("Charter wiki"), //
		CHOOSE_COLOR_FOR("Choose color for %s"), //
		CHORD_NAME_INCORRECT(
				"Chord name %s seems to be incorrect or use symbols not allowed in the game (like M instead of Maj)"), //
		CHORD_WITH_NOTE_TAILS("Chord with note tails without any techniques"), //
		CHORD_WITH_SPLIT_AND_ONLY_BOX("Chord has both Split and Only box flags marked"), //
		CLONE_ARRANGEMENT("Clone arrangement"), //
		CLONE_VOCAL_PATH("Clone vocal path"), //
		CONFIG("Config"), //
		CONFIG_AUDIO("Audio"), //
		CONFIG_DISPLAY("Display"), //
		CONFIG_GENERAL("General"), //
		CONFIG_INSTRUMENT("Instrument"), //
		CONFIG_SECRETS("Secrets"), //
		CONFIGS_AND_LOGS("Open configs and logs folder"), //
		CONFIGS_AND_LOGS_MESSAGE("Configs and logs folder is %s"), //
		COPY("Copy"), //
		COPY_ALL_FILES("Copy all files?"), //
		COPY_ALL_FILES_MESSAGE("Copy all files? If not, only project and main audio will be moved."), //
		COPY_AUDIO("Copy audio?"), //
		COPY_AUDIO_TO_PROJECT_FOLDER("Do you want to copy the audio file to the project folder?"), //
		COULDNT_CREATE_FOLDER_CHOOSE_DIFFERENT("Couldn't create folder with this name, please change the name"), //
		COULDNT_IMPORT_GP5("Couldn't properly import Guitar Pro 3/4/5 file"), //
		COULDNT_IMPORT_GP7("Couldn't properly import Guitar Pro 7/8 file"), //
		COULDNT_IMPORT_MIDI("Couldn't properly import %s"), //
		COULDNT_LOAD_AUDIO("Couldn't load audio from %s, reason: %s"), //
		COULDNT_PAN_AUDIO("Couldn't pan audio: %s"), //
		COULDNT_READ_TXT("Couldn't import file %s, unrecognized format"), //
		COULDNT_RUN_UPDATE_SCRIPT(
				"Couldn't run update script, run the program as administrator, install update manually or install it in a different folder"), //
		CREATE_DEFAULT_STRETCHES_IN_BACKGROUND("Create stretched audio in the background when new song is made"), //
		CREATE_FHP_AUTOMATICALLY("Create FHP automatically"), //
		CUT("Cut"), //
		OPEN_CURRENT_SONG_FOLDER("Open current song folder"), //
		CURRENT_SONG_FOLDER("Current song folder: %s"), //
		DECREASE_LENGTH("Decrease length"), //
		DECREASE_LENGTH_FAST("Decrease length fast"), //
		DELETE("Delete"), //
		DELETE_RELATED("Delete notes with related items"), //
		DELETE_ARRANGEMENT("Delete arrangement"), //
		DELETE_ARRANGEMENT_POPUP_MSG("Are you sure you want to delete arrangement %s?"), //
		DELETE_ARRANGEMENT_POPUP_TITLE("Delete arrangement?"), //
		DELETE_VOCAL_PATH("Delete vocal path"), //
		DELETE_VOCAL_PATH_POPUP_MSG("Are you sure you want to delete vocal path %s?"), //
		DELETE_VOCAL_PATH_POPUP_TITLE("Delete vocal path?"), //
		DIRECTORY_DOESNT_EXIST("Directory doesn't exist"), //
		DISTANCE_TYPE_BEATS("1/x beat"), //
		DISTANCE_TYPE_MILISECONDS("ms"), //
		DISTANCE_TYPE_NOTES("1/x note"), //
		DUPLICATED_COUNT_PHRASE("Duplicated COUNT phrase"), //
		DUPLICATED_END_PHRASE("Duplicated END phrase"), //
		EDIT_MENU("Edit"), //
		EDITING("Editing"), //
		ERROR("Error: %s"), //
		ERRORS_TAB_DESCRIPTION("Description"), //
		ERRORS_TAB_POSITION("Position"), //
		ERRORS_TAB_SEVERITY("Severity"), //
		EXIT("Exit"), //
		EXPLOSIONS("Explosions"), //
		EXPLOSIONS_SHAKY_CAM("Shaky cam"), //
		FAST_FORWARD_TOOLTIP("Fast forwards the song"), //
		FHP_INSIDE_HAND_SHAPE("Fret Hand Position change inside a Hand Shape"), //
		FHP_PANE("FHP"), //
		FHP_STARTS_ON_WRONG_FRET("Fret Hand Position starts on fret below or equal to capo/0"), //
		FHP_TOO_CLOSE_TO_NEXT("Fret Hand Position too close to next one (<%d ms)"), //
		FHP_TOP_FRET_TOO_HIGH("Fret Hand Position has top fret above max fret"), //
		FHP_WIDTH("Width"), //
		FINGER_1("Finger 1"), //
		FINGER_2("Finger 2"), //
		FINGER_3("Finger 3"), //
		FINGER_4("Finger 4"), //
		FINGER_T("Finger thumb"), //
		FILE_MENU("File"), //
		FILE_MENU_IMPORT_RS_SHOWLIGHTS("RS showlights XML"), //
		FINGER_NOT_SET_FOR_FRETTED_STRING("Finger not set for fretted string in template [%d] - string %d"), //
		FINGER_SET_FOR_OPEN_STRING("Finger set for open string in template [%d] - string %d"), //
		FIRST_BEAT_BEFORE_10_SECONDS("First beat is set before 10 seconds have passed"), //
		FIRST_FINGER_ON_NOT_LOWEST_FRET(
				"First finger set on fret that's not lowest non-open fret in template [%d] - string %d"), //
		FOLDER_EXISTS("Given folder already exists"), //
		FOLDER_EXISTS_MSG("Do you want to use existing folder?"), //
		FORCE_ARPEGGIO_IN_RS("in RS"), //
		FORCE_EXPORT("Force export (only after consultation)"), //
		FPS("FPS"), //
		FRET("Fret"), //
		FINGER_DIFFERENT_THAN_IN_ARPEGGIO_HANDSHAPE(
				"Finger in sound is different than finger in hand shape under it on the same string"), //
		FINGER_OPERATIONS("Finger operations"), //
		FRET_DIFFERENT_THAN_IN_ARPEGGIO_HANDSHAPE(
				"Fret in sound is different than fret in hand shape under it on the same string"), //
		FRETS("Frets"), //
		GENERATE_FHP("Generate FHP"), //
		GO_PLAY_ALONG("GoPlayAlong file"), //
		GUITAR_ARRANGEMENT("Guitar arrangement"), //
		GUITAR_EVENT_POINT_PANE("Event point"), //
		GP_FILE_IMPORT_OPTIONS("GP file import options"), //
		GP_FILES_FOLDER("GP files folder"), //
		GRAPHIC_CONFIG_PANE("Graphic config"), //
		GRID_TYPE_BEAT("Beat"), //
		GRID_TYPE_BEAT_TOOLTIP("Grid will appear every 1/x of a beat"), //
		GRID_TYPE_NOTE("Note"), //
		GRID_TYPE_NOTE_TOOLTIP("Grid will appear every 1/x note"), //
		HALVING_BPM_MUST_START_ON_MEASURE_BEGINNING("You can only halve BPM from the beginning of a measure"), //
		HALVING_BPM_UNEVEN_BEATS_IN_MEASURE("Uneven beats count, can't halve BPM"), //
		HAMMER_ON_ON_FRET_ZERO("Hammer on on fret zero"), //
		HIGH_PASS("High"), //
		HIGH_PASS_SETTINGS("High pass settings"), //
		HIGH_PASS_TOOLTIP(
				"<html>High pass filter filters out frequencies below given value<br/>Right click for settings</html>"), //
		IGNORE_ARRANGEMENT("Ignore arrangement"), //
		IMPORT_TEMPO_MAP("Import tempo map"), //
		IMPORTING_AUDIO("Importing audio"), //
		IMPORT_AUDIO_AS_STEM("Import audio as stem?"), //
		IMPORT_LRC_VOCALS("Import LRC vocals file"), //
		IMPORT_USC_VOCALS("Import USC vocals file"), //
		INCREASE_LENGTH("Increase length"), //
		INCREASE_LENGTH_FAST("Increase length fast"), //
		INPUT_SIZE("Input size"), //
		INSERT_EVENT_POINT("Insert event point"), //
		INSERT_FHP("Insert FHP"), //
		INSERT_HAND_SHAPE("Insert hand shape"), //
		INSERT_SHOWLIGHT("Insert showlight"), //
		INSERT_TONE_CHANGE("Insert tone change"), //
		INSERT_VOCAL("Insert vocal"), //
		INVERT_STRINGS("Invert strings"), //
		INVERT_STRINGS_IN_PREVIEW("Invert strings in preview"), //
		LEFT_HANDED("Left handed"), //
		LEVEL("Level"), //
		LINKED_NOTE_HAS_NO_LENGTH("Note that's linked to has no length"), //
		LOW_PASS("Low"), //
		LOW_PASS_SETTINGS("Low pass settings"), //
		LOW_PASS_TOOLTIP(
				"<html>Low pass filter filters frequencies above certain value<br/>Right click for settings</html>"), //
		LRC_FILE("LRC file"), //
		LRC_IMPORTED_SUCCESSFULLY("LRC vocals imported successfully"), //
		MAIN_AUDIO("Main audio"), //
		MARKER_POSITION_PX("Marker position (px)"), //
		MAX_BEND_VALUE("Max bend value"), //
		MAX_STRINGS("Max strings"), //
		MEASURE_ADD("Add measure"), //
		MEASURE_REMOVE("Remove measure"), //
		MIDI_IMPORT_PANE("Midi import"), //
		MIDI_IMPORT_TEMPO_MAP("Import tempo map"), //
		MIDI_IMPORT_VOCALS("Import vocals"), //
		MIDI_SOUND_DELAY("Midi sound delay (ms)"), //
		MINIMAL_NOTE_LENGTH("Minimal note length"), //
		MINIMAL_NOTE_SPACE("Minimal space between notes"), //
		MISSING_ARRANGEMENT_FILE("Missing arrangement file %s"), //
		MOVE_FRET_DOWN("Move notes one fret down"), //
		MOVE_FRET_DOWN_OCTAVE("Move notes twelve frets down"), //
		MOVE_FRET_UP("Move notes one fret up"), //
		MOVE_FRET_UP_OCTAVE("Move notes twelve frets up"), //
		MUSIC_FOLDER("Music folder"), //
		NAME_CANT_BE_EMPTY("Name can't be empty"), //
		NEW_ARRANGEMENT("New arrangement..."), //
		NEW_PROJECT("New project"), //
		NEW_PROJECT_EMPTY("Empty project"), //
		NEW_PROJECT_RS_XML("Project from RS XML"), //
		NEW_PROJECT_GP7("Project from GP7+ file"), //
		NEW_VERSION("New version"), //
		NEW_VERSION_AVAILABLE_DOWNLOAD("New version %s is available, you are on %s, open the download page?"), //
		NEW_VERSION_AVAILABLE_UPDATE("New version %s is available, you are on %s, download the update?"), //
		NEW_VOCAL_PATH("New vocal path..."), //
		NEXT_BEAT("Next beat"), //
		NEXT_GRID_POSITION("Next grid position"), //
		NEXT_ITEM("Next item"), //
		NEXT_ITEM_TYPE("Next item type"), //
		NEXT_ITEM_WITH_SELECT("Next item with select"), //
		NEXT_ITEM_WITH_SELECT_CTRL("Next item with add select"), //
		NEXT_ITEM_WITH_SELECT_CTRL_SHIFT("Next item with group add select"), //
		NEXT_ITEM_WITH_SELECT_SHIFT("Next item with group select"), //
		NO_PHRASES_IN_ARRANGEMENT("No phrases in arrangement"), //
		NO_COUNT_PHRASE_IN_ARRANGEMENT("No COUNT phrase in arrangement"), //
		NO_END_PHRASE_IN_ARRANGEMENT("No END phrase in arrangement"), //
		NO_SECTIONS_IN_ARRANGEMENT("No sections in arrangement"), //
		NOTE_FRET_BELOW_CAPO("Note fret is below capo, for open string it should be equal"), //
		NOTE_FRET_OPERATIONS("Note fret operations"), //
		NOTE_IN_WRONG_FHP("Note in wrong FHP"), //
		NOTE_SLIDE_FROM_OPEN_STRING("Slide starts on open string"), //
		NOTE_SLIDE_NOT_LINKED("Pitched note slide is not linked to next note"), //
		NOTE_SLIDES_INTO_CHORD("Note slide ends on a chord, should end on note"), //
		NOTE_SLIDES_INTO_WRONG_FRET("Note slide ends on a different fret than next note on string %d"), //
		NOTE_SLIDE_ENDS_ON_DIFFERENT_FINGER("Note slide ends on different finger on string %d"), //
		NOTE_STRING_SELECTION_OPERATIONS("Note string selection operations"), //
		NOTE_STRING_TOGGLE_OPERATIONS("Note string toggle operations"), //
		NOTE_WITHOUT_FHP("Note without FHP"), //
		NUMBER_0("Number 0"), //
		NUMBER_1("Number 1"), //
		NUMBER_2("Number 2"), //
		NUMBER_3("Number 3"), //
		NUMBER_4("Number 4"), //
		NUMBER_5("Number 5"), //
		NUMBER_6("Number 6"), //
		NUMBER_7("Number 7"), //
		NUMBER_8("Number 8"), //
		NUMBER_9("Number 9"), //
		OFFSET_MS_FIELD("Offset (ms):"), //
		OPEN_LAST_PROJECT("Open last project..."), //
		OPEN_PROJECT("Open project"), //
		OVERLAPPING_EVENT_POINT("Overlapping event point"), //
		OVERLAPPING_FHP("Overlapping FHP"), //
		OVERLAPPING_HAND_SHAPE("Overlapping hand shape"), //
		OVERLAPPING_SHOWLIGHT("Overlapping showlight"), //
		OVERLAPPING_SOUND("Overlapping sound"), //
		OVERLAPPING_TONE_CHANGE("Overlapping tone change"), //
		PASS_FILTER_ALGORITHM("Algorithm"), //
		PASS_FILTER_CENTER_FREQUENCY("Center frequency"), //
		PASS_FILTER_FREQUENCY("Frequency"), //
		PASS_FILTER_FREQUENCY_WIDTH("Frequency width"), //
		PASS_FILTER_ORDER("Order"), //
		PASS_FILTER_RIPPLE_DB("Ripple dB"), //
		PASTE("Paste"), //
		PHRASE_INSIDE_HAND_SHAPE("Phrase inside a Hand Shape"), //
		PHRASE_NAME("Phrase name"), //
		PICKED_BASS("Picked"), //
		PITCH_FROM("Change pitch from"), //
		PITCH_SHIFTING_AUDIO("Pitch shifting audio: %s"), //
		PITCH_TO("to"), //
		PITCH_MUST_BE_POSITIVE("Pitch must be positive"), //
		PLAY_TOOLTIP("Plays the song at set speed"), //
		PREVIOUS_BEAT("Previous beat"), //
		PREVIOUS_GRID_POSITION("Previous grid position"), //
		PREVIOUS_ITEM("Previous item"), //
		PREVIOUS_ITEM_TYPE("Previous item type"), //
		PREVIOUS_ITEM_WITH_SELECT("Previous item with select"), //
		PREVIOUS_ITEM_WITH_SELECT_CTRL("Previous item with add select"), //
		PREVIOUS_ITEM_WITH_SELECT_CTRL_SHIFT("Previous item with group add select"), //
		PREVIOUS_ITEM_WITH_SELECT_SHIFT("Previous item with group select"), //
		PROJECT_FILE_READING_ERROR("Error when reading the project file %s: %s"), //
		PULL_OFF_ON_HIGHER_EQUAL_FRET("Pull off on a higher or equal fret"), //
		PULL_OFF_WITHOUT_NOTE_BEFORE("Pull off without note before"), //
		QUALITY_HIGH("High"), //
		QUALITY_LOW("Low"), //
		REARRANGE_ARRANGEMENTS("Rearrange arrangements"), //
		REARRANGE_VOCAL_PATHS("Rearrange vocal paths"), //
		REDO("Redo"), //
		REMOVE_GRID_TRIPLET("Remove grid triplet"), //
		REMOVE_STEM_CONFIRMATION_TITLE("Remove stem?"), //
		REMOVE_STEM_CONFIRMATION("Are you sure you want to remove stem %s?"), //
		REWIND_TOOLTIP("Rewinds the song"), //
		RS_SHOWLIGHTS_FILE("RS showlights file (XML)"), //
		RS_SHOWLIGHTS("RS showlights"), //
		SAVE_AS("Save as..."), //
		SECOND_VIEW("Second view"), //
		SECTION_AMBIENT("Ambient"), //
		SECTION_BREAKDOWN("Breakdown"), //
		SECTION_BRIDGE("Bridge"), //
		SECTION_BUILDUP("Buildup"), //
		SECTION_CHORUS("Chorus"), //
		SECTION_FADE_IN("Fade in"), //
		SECTION_FADE_OUT("Fade out"), //
		SECTION_HEAD("Head"), //
		SECTION_HOOK("Hook"), //
		SECTION_INTERLUDE("Interlude"), //
		SECTION_INTRO("Intro"), //
		SECTION_MELODY("Melody"), //
		SECTION_MODULATED_BRIDGE("Modulated bridge"), //
		SECTION_MODULATED_CHORUS("Modulated chorus"), //
		SECTION_MODULATED_VERSE("Modulated verse"), //
		SECTION_NO_GUITAR("No guitar"), //
		SECTION_OUTRO("Outro"), //
		SECTION_POST_BRIDGE("Post bridge"), //
		SECTION_POST_CHORUS("Post chorus"), //
		SECTION_POST_VERSE("Post verse"), //
		SECTION_PRE_BRIDGE("Pre bridge"), //
		SECTION_PRE_CHORUS("Pre chorus"), //
		SECTION_PRE_VERSE("Pre verse"), //
		SECTION_RIFF("Riff"), //
		SECTION_SILENCE("Silence"), //
		SECTION_SOLO("Solo"), //
		SECTION_TAPPING("Tapping"), //
		SECTION_TRANSITION("Transition"), //
		SECTION_TYPE("Section"), //
		SECTION_VAMP("Vamp"), //
		SECTION_VARIATION("Variation"), //
		SECTION_VERSE("Verse"), //
		SECTION_WITHOUT_PHRASE("Section without phrase"), //
		SEEKING_ITEM_WITH_SELECT("Seeking item with select"), //
		SELECT_ALL("Select all"), //
		SELECT_LIKE("Select like"), //
		SELECT_NOTES_BY_TAILS("Select notes by tails"), //
		SET_DEFAULT_START_SILENCE("Set default starting silence"), //
		SET_HAND_SHAPE_TEMPLATE_ON_CHORDS("Set hand shape template on chords"), //
		SET_LENGTH("Set length"), //
		SET_LENGTH_TO_SECONDS("Set length to be this many seconds:"), //
		SETTING_SILENCE_WITHOUT_MOVING_FIRST_BEAT("First beat wasn't moved"), //
		SETTING_SILENCE_WITHOUT_MOVING_FIRST_BEAT_MESSAGE(
				"First beat wasn't moved, are you sure it's placed correctly?"), //
		SETTING_SILENCE_WITHOUT_TEMPO_SET("Setting silence without tempo set"), //
		SETTING_SILENCE_WITHOUT_TEMPO_SET_MESSAGE(
				"The tempo map seems to have default BPM and no edits, the generated beats will have the same BPM as the current first beat.\nAre you sure the song starts at 120 BPM?"), //
		SEVERITY_ERROR("Error!"), //
		SEVERITY_WARNING("Warning"), //
		SHORTCUTS_SET_CHARTER_DEFAULT("Charter default"), //
		SHORTCUTS_SET_CURRENT("Current"), //
		SHORTCUTS_SET_EOF_DEFAULT("EoF default"), //
		SHOW_CHORD_BOXES("Show chord boxes"), //
		SHOW_CHORD_IDS("Show chord ids"), //
		SHOW_GRID("Show grid"), //
		SHOW_NOTE_NAMES("Show note names"), //
		SHOW_TEMPO_INSTEAD_OF_BPM("Show tempo instead of BPM"), //
		SHOWLIGHT_ADD("Add showlight"), //
		SHOWLIGHT_BEAMS_BLUE("Blue beams"), //
		SHOWLIGHT_BEAMS_BLUE_PLUS("Blue extended beams"), //
		SHOWLIGHT_BEAMS_GREEN("Green beams"), //
		SHOWLIGHT_BEAMS_LIGHT_BLUE("Light blue beams"), //
		SHOWLIGHT_BEAMS_MAGENTA("Magenta beams"), //
		SHOWLIGHT_BEAMS_OFF("Beams off"), //
		SHOWLIGHT_BEAMS_ORANGE("Orange beams"), //
		SHOWLIGHT_BEAMS_PINK("Pink beams"), //
		SHOWLIGHT_BEAMS_PURPLE_PLUS("Purple extended beams"), //
		SHOWLIGHT_BEAMS_RED_PLUS("Red extended beams"), //
		SHOWLIGHT_BEAMS_TEAL("Teal beams"), //
		SHOWLIGHT_BEAMS_YELLOW("Yellow beams"), //
		SHOWLIGHT_BEAMS_YELLOW_PLUS("Yellow extended beams"), //
		SHOWLIGHT_FOG_BLUE("Blue fog"), //
		SHOWLIGHT_FOG_GREEN("Green fog"), //
		SHOWLIGHT_FOG_LIGHT_BLUE("Light blue fog"), //
		SHOWLIGHT_FOG_LIGHT_GREEN("Light green fog"), //
		SHOWLIGHT_FOG_LIME("Lime fog"), //
		SHOWLIGHT_FOG_MAGENTA("Magenta fog"), //
		SHOWLIGHT_FOG_ORANGE("Orange fog"), //
		SHOWLIGHT_FOG_PINK("Pink fog"), //
		SHOWLIGHT_FOG_PURPLE("Purple fog"), //
		SHOWLIGHT_FOG_RED("Red fog"), //
		SHOWLIGHT_FOG_TEAL("Teal fog"), //
		SHOWLIGHT_FOG_YELLOW("Yellow fog"), //
		SHOWLIGHT_LASERS_OFF("Lasers off"), //
		SHOWLIGHT_LASERS_ON("Lasers on"), //
		SHOWLIGHT_PANE("Showlight"), //
		SHOWLIGHT_REMOVE("Remove showlight"), //
		SIZE_S("S"), //
		SIZE_M("M"), //
		SIZE_L("L"), //
		SIZE_XL("XL"), //
		SIZE_XXL("XXL"), //
		SLIDE_IN_SIZE("Slide in size"), //
		SLIDE_OUT_SIZE("Slide out size"), //
		SONG_FOLDER_AUDIO_FOLDER("Use audio file folder"), //
		SONG_FOLDER_GP_FOLDER("Use GP file folder"), //
		SONG_FOLDER_IN_CHARTS_DIR("Create new folder in charts directory"), //
		SONG_FOLDER_OTHER("Select other folder"), //
		SONG_FOLDER_XML_FOLDER("Use XML file folder"), //
		SONG_OPTIONS("Song options"), //
		SONGS_FOLDER("Songs folder"), //
		SOUND_DELAY("Sound delay (ms)"), //
		SOUND_PAST_LAST_PHRASE("Sound past last phrase"), //
		SOUND_SPLIT_BY_PHRASE("Sound split by phrase or linked to a sound in next phrase"), //
		SOUND_WITH_TREMOLO_OR_VIBRATO_WITHOUT_TAIL("Sound has tremolo or vibrato and no sustain"), //
		SPECIAL_PASTE("Special paste"), //
		SPEED_DECREASE("Decrease speed"), //
		SPEED_DECREASE_FAST("Decrease speed fast"), //
		SPEED_INCREASE("Increase speed"), //
		SPEED_INCREASE_FAST("Increase speed fast"), //
		SQUASH_LEVELS("Squash levels"), //
		STARTING_TONE("Starting tone"), //
		STUDYING_AUDIO("Studying audio: %s"), //
		SUPPORTED_MUSIC_FILE("Flac, Mp3, Ogg or Wav file"), //
		STRING_0("String 0"), //
		STRING_1("String 1"), //
		STRING_2("String 2"), //
		STRING_3("String 3"), //
		STRING_4("String 4"), //
		STRING_5("String 5"), //
		STRING_6("String 6"), //
		STRING_7("String 7"), //
		STRING_8("String 8"), //
		STRING_9("String 9"), //
		SWITCH_TYPING_PART("Switch typing part"), //
		TAB_3D_PREVIEW("3D preview"), //
		TAB_CHORD_TEMPLATES_EDITOR("Chord templates"), //
		TAB_ERRORS("Errors"), //
		TAB_HELP("Help"), //
		TAB_PDF("PDF"), //
		TAB_QUICK_EDIT("Quick edit"), //
		TAB_TEXT("Text"), //
		TAP_ON_FRET_ZERO("Tap on fret zero"), //
		TEMPO_MAP_MENU("Tempo map"), //
		THEME_BASIC("Basic"), //
		THEME_MODERN("Modern"), //
		THEME_SQUARE("Square"), //
		TOGGLE_ANCHOR("Toggle anchor"), //
		TOGGLE_BAND_PASS_FILTER("Toggle band pass filter"), //
		TOGGLE_CLAPS("Toggle claps"), //
		TOGGLE_HIGH_PASS_FILTER("Toggle high pass filter"), //
		TOGGLE_IGNORE("Toggle ignore"), //
		TOGGLE_IGNORE_INDEPENDENTLY("Toggle ignore independently"), //
		TOGGLE_LOW_PASS_FILTER("Toggle low pass filter"), //
		TOGGLE_METRONOME("Toggle metronome"), //
		TOGGLE_MIDI("Toggle midi notes"), //
		TOGGLE_NOTE_1("Toggle note on string 1"), //
		TOGGLE_NOTE_2("Toggle note on string 2"), //
		TOGGLE_NOTE_3("Toggle note on string 3"), //
		TOGGLE_NOTE_4("Toggle note on string 4"), //
		TOGGLE_NOTE_5("Toggle note on string 5"), //
		TOGGLE_NOTE_6("Toggle note on string 6"), //
		TOGGLE_NOTE_7("Toggle note on string 7"), //
		TOGGLE_NOTE_8("Toggle note on string 8"), //
		TOGGLE_NOTE_9("Toggle note on string 9"), //
		TOGGLE_ONLY_BOX("Toggle only box"), //
		TOGGLE_ONLY_BOX_INDEPENDENTLY("Toggle only box independently"), //
		TOGGLE_PASS_NOTES("Toggle pass notes"), //
		TOGGLE_PASS_NOTES_INDEPENDENTLY("Toggle pass notes independently"), //
		TOGGLE_SLAP_POP("Toggle Slap/Pop"), //
		TOGGLE_SLAP_POP_INDEPENDENTLY("Toggle Slap/Pop independently"), //
		TOGGLE_SPLIT("Toggle split"), //
		TOGGLE_SPLIT_INDEPENDENTLY("Toggle split independently"), //
		TOGGLE_WAVEFORM_GRAPH("Toggle waveform drawing"), //
		TOOLBAR_CLAPS("Claps"), //
		TOOLBAR_CLAPS_TOOLTIP("Plays a tick every time marker goes past a note while playing"), //
		TOOLBAR_GRID_SIZE("Grid Size: 1/"), //
		TOOLBAR_METRONOME("Metronome"), //
		TOOLBAR_METRONOME_TOOLTIP("Plays a tick every time marker goes past a beat while playing"), //
		TOOLBAR_MIDI("MIDI"), //
		TOOLBAR_MIDI_TOOLTIP("Plays midi notes for each guitar note"), //
		TOOLBAR_REPEATER("Repeater"), //
		TOOLBAR_REPEATER_TOOLTIP("Repeats a selected part of the song"), //
		TOOLBAR_RMS("RMS"), //
		TOOLBAR_RMS_TOOLTIP("Enables highlighting parts with high Root Mean Square (high volume) for the waveform"), //
		TOOLBAR_SFX_VOLUME("SFX"), //
		TOOLBAR_SFX_VOLUME_TOOLTIP("Special effects (midi, ticks) volume, press right click for stem selection"), //
		TOOLBAR_SLOWED_PLAYBACK_SPEED("Playback speed"), //
		TOOLBAR_VOLUME("Volume"), //
		TOOLBAR_VOLUME_TOOLTIP("Song volume, press right click for stem selection"), //
		TOOLBAR_WAVEFORM("Waveform"), //
		TOOLBAR_WAVEFORM_TOOLTIP("Shows a waveform of the current audio"), //
		TRANSFORMING_WAV_TO_OGG("Transforming WAV to OGG<br>Time elapsed: %s"), //
		TUNING_PITCH("Tuning pitch"), //
		TXT_FILE("Text file"), //
		UNDO("Undo"), //
		UNPITCHED_NOTE_SLIDE_LINKED("Unpitched note slide is linked to next note"), //
		UNSUPPORTED_MUSIC_FORMAT("Unsupported music format!"), //
		USC_IMPORTED_SUCCESSFULLY("USC vocals imported successfully"), //
		VOCAL_ARRANGEMENT("Vocal arrangement"), //
		VOCAL_PATH("Vocal path"), //
		VOCAL_PATH_COLOR("Color"), //
		VOCAL_PATH_NAME("Name"), //
		VOCAL_PATH_OPTIONS("Vocal path options"), //
		VOCALS_EXIST("Vocals exist"), //
		VOCALS_EXIST_REPLACE_QUESTION("Vocals exist, replace them with new vocals from import?"), //
		WARNING("Warning"), //
		WRITING_FLAC_FILE("Writing FLAC file<br>Time elapsed: %s"), //
		WRITING_WAV_FILE("Writing WAV file<br>Time elapsed: %s"), //
		FIRST_FINGER_NOT_ON_FIRST_FHP_FRET("First finger is not on first fret in FHP"), //
		XML_IMPORT_TYPE("XML import type"), //
		XML_IMPORT_AS("Choose what to import the XML as"), //
		ZOOM_IN("Zoom in"), //
		ZOOM_IN_FAST("Zoom in fast"), //
		ZOOM_OUT("Zoom out"), //
		ZOOM_OUT_FAST("Zoom out fast"), //

		FILE_MENU_IMPORT("Import"), //
		FILE_MENU_IMPORT_RS_GUITAR("RS guitar arrangement XML"), //
		FILE_MENU_IMPORT_RS_VOCALS("RS vocals arrangement XML"), //
		FILE_MENU_IMPORT_GP("Guitar Pro (3-5, 7-8) file"), //
		FILE_MENU_IMPORT_MIDI_TEMPO("Tempo from Midi file"), //
		SAVE_PROJECT("Save project"), //
		SAVE_PROJECT_AS("Save project as..."), //
		SHORTCUT_CONFIG("Shortcut config"), //
		FILE_MENU_GRAPHIC_OPTIONS("Graphic options"), //
		FILE_MENU_COLOR_OPTIONS("Color options"), //
		FILE_MENU_TEXTURING_OPTIONS("Texturing options"), //

		GUITAR_BEAT_PANE("Guitar beat options"), //
		GUITAR_BEAT_PANE_PHRASE_SOLO("Solo"), //
		EVENT_ADD("Add event"), //
		GUITAR_BEAT_PANE_EVENT_REMOVE("Remove event"), //

		GUITAR_MENU("Guitar"), //
		MOVE_TO_START("Move to start"), //
		MOVE_TO_END("Move to end"), //
		MOVE_TO_FIRST_ITEM("Move to first item"), //
		MOVE_TO_LAST_ITEM("Move to last item"), //
		MOVE_STRING_UP("Move notes string up"), //
		MOVE_STRING_DOWN("Move notes string down"), //
		MOVE_STRING_UP_SIMPLE("Move notes string up keeping the frets"), //
		MOVE_STRING_DOWN_SIMPLE("Move notes string down keeping the frets"), //
		NOTE_STATUS_OPERATIONS("Note status operations"), //
		TOGGLE_MUTE("Toggle mutes"), //
		TOGGLE_MUTE_INDEPENDENTLY("Toggle mutes independently"), //
		TOGGLE_HOPO("Toggle HO/PO"), //
		TOGGLE_HOPO_INDEPENDENTLY("Toggle HO/PO independently"), //
		TOGGLE_HARMONIC("Toggle harmonic"), //
		TOGGLE_HARMONIC_INDEPENDENTLY("Toggle harmonic independently"), //
		TOGGLE_ACCENT("Toggle accent"), //
		TOGGLE_ACCENT_INDEPENDENTLY("Toggle accent independently"), //
		TOGGLE_VIBRATO("Toggle vibrato"), //
		TOGGLE_VIBRATO_INDEPENDENTLY("Toggle vibrato independently"), //
		TOGGLE_TREMOLO("Toggle tremolo"), //
		TOGGLE_TREMOLO_INDEPENDENTLY("Toggle tremolo independently"), //
		TOGGLE_LINK_NEXT("Toggle link next"), //
		TOGGLE_LINK_NEXT_INDEPENDENTLY("Toggle link next independently"), //
		MARK_HAND_SHAPE("Mark hand shape"), //
		GUITAR_MENU_EDIT_HAND_SHAPE("Edit hand shape"), //
		GUITAR_MENU_AUTOCREATE_FHP("Autocreate Fret Hand Positions"), //
		TOGGLE_PREVIEW_WINDOW("Windowed preview"), //
		TOGGLE_BORDERLESS_PREVIEW_WINDOW("Borderless windowed preview"), //

		TEMPO_BEAT_PANE("Tempo beat options"), //
		TEMPO_BEAT_PANE_BPM("BPM"), //
		TEMPO_BEAT_PANE_BEATS_IN_MEASURE("Beats in measure"), //
		TEMPO_BEAT_PANE_NOTE_DENOMINATOR("Note denominator"), //

		INFO_MENU("Info"), //
		INFO_MENU_LANGUAGE("Language"), //
		INFO_MENU_VERSION("Version"), //
		LICENSES("Licenses"), //
		LIBRARIES_USED("Libraries used:\n%s"), //
		INFO_MENU_DONATION("Donate for development"), //

		MUSIC_MENU("Music"), //
		TOGGLE_REPEAT_END("Set repeater end"), //
		TOGGLE_REPEAT_START("Set repeater start"), //
		TOGGLE_REPEATER("Toggle repeater"), //

		ITEMS_MENU("Items"), //
		GRID_OPTIONS("Grid options"), //
		SNAP_ALL("Snap all items inbetween to grid"), //
		SNAP_SELECTED("Snap selected items to grid"), //
		DOUBLE_GRID("Double grid resolution"), //
		HALVE_GRID("Halve grid resolution"), //

		SLIDE_PANE("Slide options"), //
		SLIDE_PANE_FRET("Slide to"), //
		SLIDE_PANE_UNPITCHED("Unpitched"), //

		SONG_OPTIONS_PANE("Song options"), //
		SONG_OPTIONS_TITLE("Title"), //
		SONG_OPTIONS_ARTIST_NAME("Artist name"), //
		SONG_OPTIONS_ARTIST_NAME_SORTING("Artist name (sorting)"), //
		SONG_OPTIONS_ALBUM("Album"), //
		SONG_OPTIONS_YEAR("Year"), //
		SONG_OPTIONS_CROWD_SPEED("Crowd speed"), //

		ADD_SILENCE_PANE("Add silence"), //
		ADD_SILENCE_SECONDS("Add this many seconds of silence:"), //
		ADD_SILENCE_TYPE_ADD("Add silence"), //
		ADD_SILENCE_TYPE_SET("Set silence"), //

		ADD_DEFAULT_SILENCE_PANE("Add silence"), //
		ADD_DEFAULT_SILENCE_BARS("Add this many bars of silence after 10s:"), //

		ARRANGEMENT_OPTIONS_PANE("Arrangement options"), //
		ARRANGEMENT_OPTIONS_TYPE("Arrangement type"), //
		ARRANGEMENT_OPTIONS_SUBTYPE("Arrangement subtype"), //
		ARRANGEMENT_OPTIONS_TUNING_TYPE("Tuning"), //
		ARRANGEMENT_OPTIONS_STRINGS("Strings"), //
		ARRANGEMENT_OPTIONS_CAPO("Capo"), //
		ARRANGEMENT_OPTIONS_MOVE_FRETS("Move frets on tuning change"), //

		VOCAL_PANE_CREATION("Vocal creation"), //
		VOCAL_PANE_EDIT("Vocal edit"), //
		VOCAL_PANE_LYRIC("Lyric"), //
		VOCAL_PANE_WORD_PART("Word part"), //
		VOCAL_PANE_PHRASE_END("Phrase end"), //

		VOCALS_MENU("Vocals"), //
		EDIT_VOCALS("Edit selected vocals"), //
		TOGGLE_WORD_PART("Toggle word part"), //
		TOGGLE_PHRASE_END("Toggle phrase end"), //

		HAND_SHAPE_PANE("Hand shape edit"), //

		CHORD_NAME("Chord name"), //
		CHORD_NAME_ADVICE("Chord name advice"), //
		SET_TEMPLATE_ON_CHORDS("Set template on chords"), //

		STRING("String"), //
		CHORD_TEMPLATE_FINGER("Finger"), //

		MUTE("Mute:"), //
		MUTE_FULL("Full"), //
		MUTE_PALM("Palm"), //
		MUTE_NONE("None"), //

		HOPO("HOPO:"), //
		HOPO_HAMMER_ON("HO"), //
		HOPO_PULL_OFF("PO"), //
		HOPO_TAP("Tap"), //
		HOPO_NONE("None"), //

		BASS_PICKING_TECHNIQUE("Bass picking:"), //
		BASS_PICKING_POP("Pop"), //
		BASS_PICKING_SLAP("Slap"), //
		BASS_PICKING_NONE("None"), //

		HARMONIC("Harmonic:"), //
		HARMONIC_NORMAL("Normal"), //
		HARMONIC_PINCH("Pinch"), //
		HARMONIC_NONE("None"), //

		LINK_NEXT("Link next"), //
		SPLIT_INTO_NOTES("Split"), //
		ONLY_BOX("Only box"), //
		FORCE_NOTES("Force notes"), //
		IGNORE("Ignore"), //
		PASS_NOTES("Pass notes"), //
		VIBRATO("Vibrato"), //
		TREMOLO("Tremolo"), //

		SPECIAL_GUITAR_PASTE_PANE("Special paste"), //
		SPECIAL_GUITAR_PASTE_SECTIONS("Paste sections"), //
		SPECIAL_GUITAR_PASTE_PHRASES("Paste phrases"), //
		SPECIAL_GUITAR_PASTE_EVENTS("Paste events"), //
		SPECIAL_GUITAR_PASTE_TONE_CHANGES("Paste tone changes"), //
		SPECIAL_GUITAR_PASTE_FHPS("Paste FHPs"), //
		SPECIAL_GUITAR_PASTE_SOUNDS("Paste notes"), //
		SPECIAL_GUITAR_PASTE_HAND_SHAPES("Paste hand shapes"), //

		TONE_CHANGE_PANE("Tone change options"), //
		TONE_CHANGE_TONE_NAME("Tone name"), //

		CHART_PROJECT("Chart Project"), //
		CHOOSE_FOLDER_NAME("Choose folder name"), //
		COULDNT_LOAD_PROJECT("Couldn't load project, reason:\n"), //
		COULDNT_LOAD_ARRANGEMENT("Couldn't load arrangement, reason:\n%s"), //
		EXIT_POPUP("Exit"), //
		EXIT_MESSAGE("Are you sure you want to exit?"), //
		FAST_BACKWARD("fast backward"), //
		FAST_FORWARD("fast forward"), //
		FOLDER_EXISTS_CHOOSE_DIFFERENT("Given folder already exists, choose different name"), //
		GENERATING_SLOWED_SOUND("Playback speed added to queue"), //
		GP_FILE("GP file (.gp3, .gp4, .gp5, .gp)"), //
		GP7_FILE("GP7+ file (.gp)"), //
		MOVE_BACKWARD("Move backward"), //
		MOVE_FORWARD("Move forward"), //
		LOADING("Please wait, loading..."), //
		LOADING_ARRANGEMENTS("Loading arrangements"), //
		LOADING_DONE("Loading done"), //
		LOADING_MUSIC_FILE("Loading music file"), //
		LOADING_PROJECT_FILE("Loading project file"), //
		LOADING_STEM("Loading stem"), //
		MIDI_FILE("Midi file (.mid)"), //
		MUSIC_FILE_COULDNT_BE_LOADED("Music file couldn't be loaded, reason: %s"), //
		MUSIC_DATA_NOT_FOUND(
				"Music file not found in song folder, something went wrong with copying or the file is invalid, reason: %s"), //
		MUSIC_FILE_NOT_FOUND_PICK_NEW("Music file not found in song folder, please choose new file"), //
		NO_PROJECT("No project"), //
		NOT_A_FOLDER("Given path is not a folder"), //
		OPERATION_CANCELLED("Operation cancelled"), //
		PLACE_LYRIC_FROM_TEXT("Place lyric from text"), //
		PLAY_AUDIO("Play audio"), //
		PROJECT_IS_NEWER_VERSION("Project is newer version than program handles"), //
		RS_ARRANGEMENT_FILE("RS arrangement file (XML)"), //
		RS_VOCALS_FILE("RS vocals file (XML)"), //
		SAVING_AUDIO("Saving audio"), //
		SELECT_FOLDER("Select"), //
		SLOW_BACKWARD("Slow backward"), //
		SLOW_FORWARD("Slow forward"), //
		TONE_NAME_CANT_BE_EMPTY("Tone name can't be empty"), //
		TONE_NAME_PAST_LIMIT("There are already 4 tones, can't add another tone"), //
		UNSAVED_CHANGES_POPUP("Unsaved changes"), //
		UNSAVED_CHANGES_MESSAGE("You have unsaved changes. Do you want to save?"), //
		UNSUPPORTED_FILE_TYPE("This file type is not supported"), //
		VALUE_CANT_BE_EMPTY("Value must not be empty"), //
		VALUE_MUST_BE_GE("Value must be greater or equal to %s"), //
		VALUE_MUST_BE_LE("Value must be lesser or equal to %s"), //
		VALUE_NUMBER_EXPECTED("Number expected"), //
		WRONG_FINGER_VALUE("Wrong finger name, must be one of (T, 1, 2, 3, 4)"), //
		WRONG_MUSIC_FILE("Couldn't load music file %s, reason: %s"), //

		SONG_FOLDER_SELECT("Create song folder"), //
		SONG_FOLDER_AUDIO_FILE_FOLDER("Use audio file folder (%s)"), //
		SONG_FOLDER_CREATE_NEW("Create new folder in %s"), //
		SHORTCUT_CONFIG_PANE("Shortcut config"), //
		TIME_MOVEMENT("Time movement"), //
		VOCAL_EDITING("Vocal editing"), //
		GUITAR_EDITING("Guitar editing"), //
		OTHER("Other"), //

		PAGE_TEXTURES("Textures"), //
		PAGE_THEME("Theme"), //
		GRAPHIC_CONFIG_QUALITY("Quality"), //
		GRAPHIC_CONFIG_THEME("Theme"), //
		GRAPHIC_CONFIG_NOTE_HEIGHT("Note height (px)"), //
		GRAPHIC_CONFIG_NOTE_WIDTH("Note width (px)"), //
		GRAPHIC_CONFIG_TIMING_HEIGHT("Timing height"), //
		GRAPHIC_CONFIG_PREVIEW_SCROLL_SPEED("Preview scroll speed"), //

		GRAPHIC_CONFIG_INLAY("Inlay"), //
		GRAPHIC_CONFIG_TEXTURE_PACK("Texture pack"), //

		GRAPHIC_CONFIG_CHART_MAP_PAGE("Chart map"), //
		GRAPHIC_CONFIG_CHART_MAP_HEIGHT_MULTIPLIER("Chart map size"), //

		// COLORS
		COLOR_BASE_1("Base 1"), //
		COLOR_BASE_2("Base 2"), //

		COLOR_BASE_BG_0("Base background 0"), //
		COLOR_BASE_BG_1("Base background 1"), //
		COLOR_BASE_BG_2("Base background 2"), //
		COLOR_BASE_BG_3("Base background 3"), //
		COLOR_BASE_BG_4("Base background 4"), //
		COLOR_BASE_BG_5("Base background 5"), //

		COLOR_BASE_DARK_TEXT("Dark text"), //
		COLOR_BASE_TEXT("Text"), //
		COLOR_BASE_TEXT_ERROR("Error text"), //
		COLOR_BASE_TEXT_INPUT("Input text"), //
		COLOR_BASE_TEXT_WARNING("Warning text"), //

		COLOR_BASE_BG_INPUT("Base input background"), //
		COLOR_BASE_HIGHLIGHT("Base highlight"), //
		COLOR_BASE_BUTTON("Base button"), //
		COLOR_BASE_BORDER("Base border"), //

		COLOR_NOTE_BACKGROUND("Note background"), //
		COLOR_NOTE_ADD_LINE("Note add line"), //
		COLOR_LANE("Lane"), //
		COLOR_MAIN_BEAT("Main beat"), //
		COLOR_MAIN_BEAT_DRAG("Dragged main beat"), //
		COLOR_SECONDARY_BEAT("Secondary beat"), //
		COLOR_SECONDARY_BEAT_DRAG("Dragged secondary beat"), //
		COLOR_BEAT_MARKER("Beat marker"), //
		COLOR_GRID("Grid"), //
		COLOR_GRID_DRAGGED("Dragged grid"), //
		COLOR_BOOKMARK("Bookmark"), //
		COLOR_REPEAT_MARKER("Repeat marker"), //
		COLOR_MARKER("Marker"), //
		COLOR_MARKER_TIME("Marker time text"), //
		COLOR_MARKER_TIME_BACKGROUND("Marker time background"), //
		COLOR_ARRANGEMENT_TEXT("Text on arrangment (BPM, bar, TS, events)"), //
		COLOR_SHOWLIGHT_MARKER("Showlight marker"), //
		COLOR_SHOWLIGHT_LABEL_BG("Showlight label background"), //
		COLOR_SHOWLIGHT_LABEL_TEXT("Showlight label text"), //
		COLOR_SECTION_NAME_BG("Section name background"), //
		COLOR_SECTION_COLOR("Section name text"), //
		COLOR_PHRASE_NAME_BG("Phrase name background"), //
		COLOR_PHRASE_COLOR("Phrase name text"), //
		COLOR_EVENT_BG("Event background"), //
		COLOR_HIGHLIGHT("Highlight"), //
		COLOR_VOCAL_HIGHLIGHT("Vocal highlight"), //
		COLOR_SELECT("Select"), //
		COLOR_TYPE_SELECT("Type select"), //
		COLOR_WAVEFORM_COLOR("Waveform"), //
		COLOR_WAVEFORM_RMS_COLOR("Waveform RMS"), //
		COLOR_TIME_SCALE("Time scale markers"), //

		COLOR_MARKER_VIEW_AREA("Chart map view area"), //
		COLOR_CHART_MAP_ANCHORED_BEAT("Chart map anchored beat"), //
		COLOR_CHART_MAP_BEAT("Chart map beat"), //

		COLOR_NOTE_FLAG_MARKER("Note flag marker"), //
		COLOR_SLIDE_NORMAL_FRET_BG("Normal slide fret background"), //
		COLOR_SLIDE_NORMAL_FRET_TEXT("Normal slide fret text"), //
		COLOR_SLIDE_UNPITCHED_FRET_BG("Unpitched slide fret background"), //
		COLOR_SLIDE_UNPITCHED_FRET_TEXT("Unpitched slide fret text"), //
		COLOR_NOTE_FULL_MUTE("Full mute"), //
		COLOR_HAMMER_ON("Hammer on"), //
		COLOR_PULL_OFF("Pull off"), //
		COLOR_TAP("Tap"), //
		COLOR_HARMONIC("Harmonic"), //
		COLOR_PINCH_HARMONIC("Pinch harmonic"), //

		COLOR_STRING_0("String 1"), //
		COLOR_STRING_1("String 2"), //
		COLOR_STRING_2("String 3"), //
		COLOR_STRING_3("String 4"), //
		COLOR_STRING_4("String 5"), //
		COLOR_STRING_5("String 6"), //
		COLOR_STRING_6("String 7"), //
		COLOR_STRING_7("String 8"), //
		COLOR_STRING_8("String 9"), //

		COLOR_CHORD_BOX("Chord box"), //
		COLOR_FHP("FHP"), //
		COLOR_HAND_SHAPE("Hand shape"), //
		COLOR_HAND_SHAPE_ARPEGGIO("Arpeggio"), //
		COLOR_HAND_SHAPE_TEXT("Hand shape text"), //
		COLOR_TONE_CHANGE("Tone change"), //
		COLOR_TONE_CHANGE_TEXT("Tone change text"), //

		COLOR_VOCAL_LINE_BACKGROUND("Vocal line background"), //
		COLOR_VOCAL_LINE_TEXT("Vocal line text"), //
		COLOR_VOCAL_TEXT("Vocal text"), //
		COLOR_VOCAL_NOTE("Vocal note"), //
		COLOR_VOCAL_NOTE_WORD_PART("Vocal note word part"), //
		COLOR_VOCAL_SELECT("Vocal selection"), //

		COLOR_PREVIEW_3D_BACKGROUND("3D Background"), //
		COLOR_PREVIEW_3D_FRET("3D Fret"), //
		COLOR_PREVIEW_3D_ACTIVE_FRET("3D Active fret"), //
		COLOR_PREVIEW_3D_HIGHLIGHTED_FRET("3D Highlighted fret"), //
		COLOR_PREVIEW_3D_CHORD_BOX("3D Chord box"), //
		COLOR_PREVIEW_3D_CHORD_BOX_DARK("3D Chord box dark"), //
		COLOR_PREVIEW_3D_CHORD_NAME("3D Chord name"), //
		COLOR_PREVIEW_3D_FULL_MUTE("3D Full mute"), //
		COLOR_PREVIEW_3D_PALM_MUTE("3D Palm mute"), //
		COLOR_PREVIEW_3D_CHORD_FULL_MUTE("3D Full mute chord"), //
		COLOR_PREVIEW_3D_CHORD_PALM_MUTE("3D Palm mute chord"), //
		COLOR_PREVIEW_3D_FHP("3D FHP"), //
		COLOR_PREVIEW_3D_FHP_FRET_COLOR("3D FHP fret"), //
		COLOR_PREVIEW_3D_LANE("3D Lane"), //
		COLOR_PREVIEW_3D_LANE_DOTTED("3D Lane dotted"), //
		COLOR_PREVIEW_3D_LANE_BORDER("3D Lane border"), //
		COLOR_PREVIEW_3D_ARPEGGIO("3D Arpeggio"), //
		COLOR_PREVIEW_3D_BEAT("3D Beat"), //
		COLOR_PREVIEW_3D_BEAT_NUMBER_ACTIVE_COLOR("3D Beat number active color"), //
		COLOR_PREVIEW_3D_LYRICS("3D Lyrics"), //
		COLOR_PREVIEW_3D_LYRICS_PASSED("3D Lyrics passed"), //
		;

		private final String defaultLabel;

		private Label(final String defaultLabel) {
			this.defaultLabel = defaultLabel;
		}

		public String label() {
			return labels.getOrDefault(name(), defaultLabel);
		}

		public String format(final Object... args) {
			return args.length == 0 ? label() : label().formatted(args);
		}

		public BufferedImage exportAsImage(final Color color, final Font font) {
			final String label = label();

			BufferedImage img = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
			Graphics2D graphics = (Graphics2D) img.getGraphics();
			QualitySettingsFor2D.setQuality(graphics);
			graphics.setFont(font);
			final Rectangle2D bounds = graphics.getFontMetrics().getStringBounds(label(), graphics);

			img = new BufferedImage((int) bounds.getWidth() + 1, (int) bounds.getHeight() + 1,
					BufferedImage.TYPE_INT_ARGB);
			graphics = (Graphics2D) img.getGraphics();
			QualitySettingsFor2D.setQuality(graphics);
			graphics.setFont(font);
			graphics.setColor(color);
			graphics.drawString(label, 0, (int) -bounds.getY());

			return img;
		}

		public void saveAsPng(final String dir, final Color color, final Font font) {
			try {
				ImageIO.write(exportAsImage(color, font), "png", new File(dir, name() + ".png"));
			} catch (final IOException e) {
				e.printStackTrace();
			}
		}
	}

	public static final String languagesFolder = new File(RW.getJarDirectory(), "languages").getAbsolutePath();

	private static Map<String, String> labels;

	public static void init() {
		final StringBuilder localizationFileBuilder = new StringBuilder();
		for (final Label label : Label.values()) {
			localizationFileBuilder.append(label.name()).append('=').append(label.defaultLabel).append('\n');
		}
		RW.write(new File(languagesFolder, "English.txt"), localizationFileBuilder.toString());

		readLocalizationFile();
	}

	private static void readLocalizationFile() {
		try {
			labels = RW.readConfig(new File(languagesFolder, Config.language + ".txt"), true);
		} catch (final Exception e) {
			Config.language = "English";
			labels = new HashMap<>();
		}
	}

	public static void changeLanguage(final String newLanguage, final CharterMenuBar charterMenuBar) {
		Config.language = newLanguage;
		Config.markChanged();

		readLocalizationFile();
		charterMenuBar.refreshMenus();
	}
}
