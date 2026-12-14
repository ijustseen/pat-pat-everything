package dev.patpateverything.client;

import net.minecraft.sounds.SoundEvent;

final class PatSounds {
	private PatSounds() {
	}

	static SoundEvent pat() {
		try {
			Class<?> manager = Class.forName("net.lopymine.patpat.client.resourcepack.PatPatClientSoundManager");
			Object sound = manager.getMethod("getPatPatSoundEvent").invoke(null);
			if (sound instanceof SoundEvent event) {
				return event;
			}
		} catch (ReflectiveOperationException ignored) {
			return null;
		}
		return null;
	}
}
