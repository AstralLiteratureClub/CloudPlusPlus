package bet.astral.cloudplusplus.minecraft.paper.mapper;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Default implementation of Paper's {@link CommandSourceStack}.
 */
public class SimpleCommandSourceStack implements CommandSourceStack {
	private final CommandSender sender;
	private final @Nullable Entity executor;
	private final @Nullable Location location;

	public SimpleCommandSourceStack(@NonNull CommandSender sender) {
		this(sender, sender instanceof Entity entity ? entity : null, null);
	}

	public SimpleCommandSourceStack(@NonNull CommandSender sender, @Nullable Location location) {
		this(sender, sender instanceof Entity entity ? entity : null, location);
	}

	public SimpleCommandSourceStack(@NonNull CommandSender sender, @Nullable Entity executor, @Nullable Location location) {
		this.sender = Objects.requireNonNull(sender, "sender cannot be null");
		this.executor = executor;
		this.location = location != null ? location.clone() : null;
	}

	public static @NonNull SimpleCommandSourceStack of(@NonNull CommandSender sender) {
		return new SimpleCommandSourceStack(sender);
	}

	public static @NonNull SimpleCommandSourceStack of(@NonNull CommandSender sender, @Nullable Location location) {
		return new SimpleCommandSourceStack(sender, location);
	}

	public static @NonNull SimpleCommandSourceStack of(@NonNull CommandSender sender, @Nullable Entity executor, @Nullable Location location) {
		return new SimpleCommandSourceStack(sender, executor, location);
	}

	@Override
	public @NonNull Location getLocation() {
		if (this.location != null) {
			return this.location.clone();
		}
		if (this.executor != null) {
			return this.executor.getLocation();
		}
		if (this.sender instanceof Entity entity) {
			return entity.getLocation();
		}
		if (this.sender instanceof BlockCommandSender blockCommandSender) {
			return blockCommandSender.getBlock().getLocation();
		}
		try {
			if (Bukkit.getServer() != null) {
				List<World> worlds = Bukkit.getWorlds();
				if (worlds != null && !worlds.isEmpty()) {
					World world = worlds.get(0);
					if (world != null) {
						return world.getSpawnLocation();
					}
				}
			}
		} catch (Throwable ignored) {
		}
		return new Location(null, 0, 0, 0);
	}

	@Override
	public @NonNull CommandSender getSender() {
		return sender;
	}

	@Override
	public @Nullable Entity getExecutor() {
		return executor;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (!(o instanceof CommandSourceStack that)) return false;
		return Objects.equals(this.sender, that.getSender()) &&
				Objects.equals(this.executor, that.getExecutor()) &&
				Objects.equals(this.getLocation(), that.getLocation());
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.sender, this.executor);
	}

	@Override
	public String toString() {
		return "SimpleCommandSourceStack{" +
				"sender=" + sender +
				", executor=" + executor +
				", location=" + getLocation() +
				'}';
	}
}
