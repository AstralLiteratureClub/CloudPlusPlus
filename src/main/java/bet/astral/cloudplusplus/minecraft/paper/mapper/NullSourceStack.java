package bet.astral.cloudplusplus.minecraft.paper.mapper;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.plugin.Plugin;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;

/**
 * Fallback {@link CommandSourceStack} representing a null or unavailable sender.
 *
 * @deprecated Prefer using {@link SimpleCommandSourceStack} or {@link CommandSourceStackToCommandSenderMapper}.
 */
@Deprecated
public class NullSourceStack implements CommandSourceStack {
	public static final NullSourceStack INSTANCE = new NullSourceStack();

	private final CommandSender sender;
	private final Location location = new Location(null, 0, 0, 0);

	public NullSourceStack() {
		CommandSender s = null;
		try {
			if (Bukkit.getServer() != null) {
				s = Bukkit.getConsoleSender();
			}
		} catch (Throwable ignored) {
		}
		if (s == null) {
			s = new NullCommandSender();
		}
		this.sender = s;
	}

	@Override
	public @NonNull Location getLocation() {
		return location.clone();
	}

	@Override
	public @NonNull CommandSender getSender() {
		return sender;
	}

	@Override
	public @Nullable Entity getExecutor() {
		return null;
	}

	/**
	 * Safe no-op {@link CommandSender} implementation used when no Bukkit server exists.
	 */
	public static class NullCommandSender implements CommandSender {
		@Override
		public void sendMessage(@NonNull String message) {}

		@Override
		public void sendMessage(@NonNull String... messages) {}

		@Override
		public void sendMessage(@Nullable UUID sender, @NonNull String message) {}

		@Override
		public void sendMessage(@Nullable UUID sender, @NonNull String... messages) {}

		@Override
		public Server getServer() {
			try {
				return Bukkit.getServer();
			} catch (Throwable ignored) {
				return null;
			}
		}

		@Override
		public @NonNull String getName() {
			return "NullSender";
		}

		@Override
		public @NonNull Component name() {
			return Component.text("NullSender");
		}

		@Override
		public CommandSender.@NonNull Spigot spigot() {
			return new CommandSender.Spigot();
		}

		@Override
		public boolean isPermissionSet(@NonNull String name) { return false; }

		@Override
		public boolean isPermissionSet(@NonNull Permission perm) { return false; }

		@Override
		public boolean hasPermission(@NonNull String name) { return false; }

		@Override
		public boolean hasPermission(@NonNull Permission perm) { return false; }

		@Override
		public PermissionAttachment addAttachment(@NonNull Plugin plugin, @NonNull String name, boolean value) { return null; }

		@Override
		public PermissionAttachment addAttachment(@NonNull Plugin plugin) { return null; }

		@Override
		public PermissionAttachment addAttachment(@NonNull Plugin plugin, @NonNull String name, boolean value, int ticks) { return null; }

		@Override
		public PermissionAttachment addAttachment(@NonNull Plugin plugin, int ticks) { return null; }

		@Override
		public void removeAttachment(@NonNull PermissionAttachment attachment) {}

		@Override
		public void recalculatePermissions() {}

		@Override
		public @NonNull Set<PermissionAttachmentInfo> getEffectivePermissions() { return Collections.emptySet(); }

		@Override
		public boolean isOp() { return false; }

		@Override
		public void setOp(boolean value) {}
	}
}
