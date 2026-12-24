package log.charter.data.types;

import static log.charter.data.song.position.virtual.IVirtualPosition.fractionalPositionManager;
import static log.charter.data.song.position.virtual.IVirtualPosition.positionManager;
import static log.charter.gui.chartPanelDrawers.common.DrawerUtils.constants;
import static log.charter.util.CollectionUtils.lastBeforeEqual;
import static log.charter.util.CollectionUtils.mapWithId;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import log.charter.data.ChartData;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.data.song.position.virtual.IVirtualPosition.PositionDataTypeManager;
import log.charter.gui.chartPanelDrawers.common.DrawerUtils.DrawerConstants;
import log.charter.services.editModes.EditMode.EditPlace;

public enum PositionType {
	FHP(false, fractionalPositionManager, (chartData, editPlace) -> chartData.fhps(editPlace),
			PositionWithIdAndType::of), //
	BEAT(false, positionManager, (chartData, editPlace) -> chartData.beats(), PositionWithIdAndType::of), //
	EVENT_POINT(false, fractionalPositionManager, (chartData, editPlace) -> chartData.eventPoints(editPlace),
			PositionWithIdAndType::of), //
	GUITAR_NOTE(true, fractionalPositionManager, (chartData, editPlace) -> chartData.sounds(editPlace),
			PositionWithIdAndType::of), //
	HAND_SHAPE(true, fractionalPositionManager, (chartData, editPlace) -> chartData.handShapes(editPlace),
			PositionWithIdAndType::of), //
	NONE(false, positionManager, (chartData, editPlace) -> new ArrayList<>(),
			(beats, id, item) -> PositionWithIdAndType.none()), //
	TONE_CHANGE(false, fractionalPositionManager, (chartData, editPlace) -> chartData.toneChanges(editPlace),
			PositionWithIdAndType::of), //
	SHOWLIGHT(false, fractionalPositionManager, (chartData, editPlace) -> chartData.showlights(),
			PositionWithIdAndType::of), //
	VOCAL(true, fractionalPositionManager, (chartData, editPlace) -> chartData.vocals(editPlace).vocals,
			PositionWithIdAndType::of);

	private static interface PositionTypeItemsSupplier<T> {
		List<T> items(ChartData chartData, EditPlace editPlace);
	}

	private static interface PositionWithIdMapper<T> {
		PositionWithIdAndType map(ImmutableBeatsMap beats, Integer id, T value);
	}

	public static class PositionTypeManager<C extends IVirtualConstantPosition, P extends C, T extends P> {
		private final PositionDataTypeManager<C, P> positionDataTypeManager;
		private final PositionTypeItemsSupplier<T> itemsSupplier;
		private final PositionWithIdMapper<T> itemMapper;

		public PositionTypeManager(final PositionDataTypeManager<C, P> positionDataTypeManager,
				final PositionTypeItemsSupplier<T> itemsSupplier, final PositionWithIdMapper<T> itemMapper) {
			this.positionDataTypeManager = positionDataTypeManager;
			this.itemsSupplier = itemsSupplier;
			this.itemMapper = itemMapper;
		}

		public Comparator<C> comparator() {
			return positionDataTypeManager.comparator();
		}

		public List<C> asConstant(final Collection<IVirtualConstantPosition> items) {
			return asConstant(items.stream());
		}

		public List<C> asConstant(final Stream<IVirtualConstantPosition> items) {
			return positionDataTypeManager.constantOf(items);
		}

		public List<T> getItems(final ChartData chartData, final EditPlace editPlace) {
			return itemsSupplier.items(chartData, editPlace);
		}

		public List<PositionWithIdAndType> getPositionsWithIdsAndTypes(final ChartData chartData,
				final EditPlace editPlace) {
			return mapWithId(itemsSupplier.items(chartData, editPlace),
					(id, item) -> itemMapper.map(chartData.beats(), id, item));
		}

		private <A extends C> Optional<Integer> findIdForPosition(final List<T> items, final A position,
				final Comparator<C> comparator) {
			final Integer id = lastBeforeEqual(items, position, comparator).findId();
			if (id == null) {
				return Optional.empty();
			}
			if (comparator.compare(items.get(id), position) != 0) {
				return Optional.empty();
			}

			return Optional.of(id);
		}

		public List<Integer> getIdsForPositions(final ChartData chartData, final EditPlace editPlace,
				final Collection<C> positions) {
			final List<T> items = itemsSupplier.items(chartData, editPlace);
			final Comparator<C> comparator = comparator();
			return positions.stream()//
					.flatMap(p -> findIdForPosition(items, p, comparator).stream())//
					.collect(Collectors.toList());
		}
	}

	public final boolean isWithEnd;
	private final PositionTypeManager<?, ?, ?> manager;

	private <C extends IVirtualConstantPosition, P extends C, T extends P> PositionType(final boolean isWithEnd,
			final PositionDataTypeManager<C, P> positionDataTypeManager,
			final PositionTypeItemsSupplier<T> itemsSupplier, final PositionWithIdMapper<T> itemMapper) {
		this.isWithEnd = isWithEnd;
		manager = new PositionTypeManager<>(positionDataTypeManager, itemsSupplier, itemMapper);
	}

	private static PositionType fromYGuitar(final DrawerConstants constants, final int y) {
		if (y < constants.toneChangeY) {
			return EVENT_POINT;
		}
		if (y < constants.fhpY) {
			return TONE_CHANGE;
		}
		if (y < constants.lanesTop) {
			return FHP;
		}
		if (y < constants.lanesBottom) {
			return GUITAR_NOTE;
		}
		if (y < constants.timingY + 2) {
			return HAND_SHAPE;
		}

		return NONE;
	}

	private static PositionType fromYTempoMap(final DrawerConstants constants, final int y) {
		if (y < constants.beatTextY) {
			return NONE;
		}
		if (y < constants.lanesBottom) {
			return BEAT;
		}

		return NONE;
	}

	private static PositionType fromYShowlights(final DrawerConstants constants, final int y) {
		if (y < constants.lanesTop) {
			return NONE;
		}
		if (y < constants.lanesBottom) {
			return SHOWLIGHT;
		}

		return NONE;
	}

	private static PositionType fromYVocals(final DrawerConstants constants, final int y) {
		if (y < constants.lanesTop) {
			return NONE;
		}
		if (y >= constants.lanesTop && y < constants.lanesBottom) {
			return VOCAL;
		}

		return NONE;
	}

	public static PositionType fromY(final ChartData chartData, final EditPlace editPlace, final int y) {
		final DrawerConstants constants = constants(chartData, editPlace);

		return switch (editPlace.editMode) {
			case GUITAR -> fromYGuitar(constants, y);
			case TEMPO_MAP -> fromYTempoMap(constants, y);
			case SHOWLIGHTS -> fromYShowlights(constants, y);
			case VOCALS -> fromYVocals(constants, y);
			case EMPTY -> NONE;
			default -> NONE;
		};
	}

	@SuppressWarnings("unchecked")
	public <C extends IVirtualConstantPosition, P extends C, T extends P> PositionTypeManager<C, P, T> manager() {
		return (PositionTypeManager<C, P, T>) manager;
	}

	@SuppressWarnings("unchecked")
	public <T> List<T> getPositions(final ChartData data, final EditPlace editPlace) {
		return (List<T>) manager.getItems(data, editPlace);
	}

	public List<PositionWithIdAndType> getPositionsWithIdsAndTypes(final ChartData data, final EditPlace editPlace) {
		return manager.getPositionsWithIdsAndTypes(data, editPlace);
	}
}