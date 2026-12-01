package log.charter.services.audio;

import static log.charter.data.config.values.AudioConfig.bufferedMs;
import static log.charter.data.config.values.AudioConfig.delay;
import static log.charter.util.CollectionUtils.firstAfter;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

import log.charter.data.config.values.AudioConfig;
import log.charter.data.song.BeatsMap.ImmutableBeatsMap;
import log.charter.data.song.position.time.Position;
import log.charter.data.song.position.virtual.IVirtualConstantPosition;
import log.charter.sound.data.AudioData;
import log.charter.sound.system.SoundSystem;
import log.charter.sound.system.data.ISoundLine;

public class TickPlayer {
	private final AudioData tick;
	private final Supplier<List<? extends IVirtualConstantPosition>> positionsSupplier;
	private final Supplier<ImmutableBeatsMap> beatsSupplier;

	public boolean on = false;
	private Double nextSoundTime = null;
	private Integer nextSoundId;
	private ISoundLine line;

	public TickPlayer(final AudioData tick, final Supplier<List<? extends IVirtualConstantPosition>> positionsSupplier,
			final Supplier<ImmutableBeatsMap> beatsSupplier) {
		this.tick = tick;
		this.positionsSupplier = positionsSupplier;
		this.beatsSupplier = beatsSupplier;
	}

	private synchronized void setNextSoundForTime(final double t) {
		final ImmutableBeatsMap beats = beatsSupplier.get();
		final Comparator<IVirtualConstantPosition> comparator = IVirtualConstantPosition.comparator(beats);
		nextSoundId = firstAfter(positionsSupplier.get(), new Position(t + bufferedMs + delay), comparator).findId();
		if (nextSoundId != null) {
			nextSoundTime = positionsSupplier.get().get(nextSoundId).toPosition(beats).position();
		}
	}

	private synchronized void closeLineIfNeeded() {
		if (line != null) {
			line.stop();
			line.close();
			line = null;
		}
	}

	public synchronized void start(final double t) {
		closeLineIfNeeded();
		line = SoundSystem.getCurrentSoundSystem().getNewLine(tick.format);
		setNextSoundForTime(t);
	}

	public synchronized void nextTime(double t) {
		final ISoundLine lineTmp = line;
		if (lineTmp == null) {
			return;
		}

		t += bufferedMs + delay;
		if (nextSoundTime == null || nextSoundTime > t) {
			while (!lineTmp.stopped() && lineTmp.wantsMoreData()) {
				lineTmp.write(new byte[32]);
			}

			return;
		}

		if (on) {
			lineTmp.write(tick.withVolume((float) (AudioConfig.getSfxVolumeWithMute() * 0.5)).data);
		}

		nextSoundId++;
		final List<? extends IVirtualConstantPosition> positions = positionsSupplier.get();
		if (nextSoundId >= positions.size()) {
			new Thread(() -> {
				try {
					Thread.sleep(100);
				} catch (final InterruptedException e) {
				}
				closeLineIfNeeded();
			}).start();
			nextSoundId = null;
			nextSoundTime = null;
		} else {
			nextSoundTime = positionsSupplier.get().get(nextSoundId).toPosition(beatsSupplier.get()).position();
		}
	}

	public synchronized void reset(final double t) {
		setNextSoundForTime(t);
	}

	public synchronized void stop() {
		closeLineIfNeeded();
		nextSoundId = null;
		nextSoundTime = null;
	}
}