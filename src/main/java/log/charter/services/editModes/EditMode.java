package log.charter.services.editModes;

import java.util.Objects;

public enum EditMode {
	EMPTY, //
	GUITAR, //
	SHOWLIGHTS, //
	TEMPO_MAP, //
	VOCALS;

	public static class EditPlace {
		public final EditMode editMode;
		public final int arrangementId;
		public final int levelId;
		public final int vocalsId;

		public EditPlace() {
			this(EditMode.EMPTY, -1, -1, -1);
		}

		public EditPlace(final EditMode editMode, final int arrangementId, final int levelId, final int vocalsId) {
			this.editMode = editMode;
			this.arrangementId = arrangementId;
			this.levelId = levelId;
			this.vocalsId = vocalsId;
		}

		public EditPlace editMode(final EditMode newEditMode) {
			return new EditPlace(newEditMode, arrangementId, levelId, vocalsId);
		}

		public EditPlace arrangementId(final int newArragementId) {
			return new EditPlace(editMode, newArragementId, levelId, vocalsId);
		}

		public EditPlace levelId(final int newLevelId) {
			return new EditPlace(editMode, arrangementId, newLevelId, vocalsId);
		}

		public EditPlace vocalsId(final int newVocalsId) {
			return new EditPlace(editMode, arrangementId, levelId, newVocalsId);
		}

		@Override
		public int hashCode() {
			return Objects.hash(arrangementId, editMode, levelId);
		}

		public boolean equals(final EditPlace other) {
			if (this == other) {
				return true;
			}
			if (other == null) {
				return false;
			}

			return arrangementId == other.arrangementId && editMode == other.editMode && levelId == other.levelId;
		}

		@Override
		public boolean equals(final Object obj) {
			if (this == obj) {
				return true;
			}
			if (obj == null) {
				return false;
			}
			if (getClass() != obj.getClass()) {
				return false;
			}

			final EditPlace other = (EditPlace) obj;
			return arrangementId == other.arrangementId && editMode == other.editMode && levelId == other.levelId;
		}
	}

	public static final EditMode[] nonEmpty = { GUITAR, SHOWLIGHTS, TEMPO_MAP, VOCALS };
	public static final EditMode[] withItems = { GUITAR, SHOWLIGHTS, VOCALS };
}
