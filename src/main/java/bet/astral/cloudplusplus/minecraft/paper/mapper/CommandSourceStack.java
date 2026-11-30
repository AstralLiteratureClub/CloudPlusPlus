package bet.astral.cloudplusplus.minecraft.paper.mapper;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Standard implementation of {@link io.papermc.paper.command.brigadier.CommandSourceStack}.
 *
 * @see SimpleCommandSourceStack
 */
public class CommandSourceStack extends SimpleCommandSourceStack {
	public CommandSourceStack(@NonNull CommandSender sender) {
		super(sender);
	}

	public CommandSourceStack(@NonNull CommandSender sender, @Nullable Location location) {
		super(sender, location);
	}

	public CommandSourceStack(@NonNull CommandSender sender, @Nullable Entity executor, @Nullable Location location) {
		super(sender, executor, location);
	}

	public static @NonNull CommandSourceStack of(@NonNull CommandSender sender) {
		return new CommandSourceStack(sender);
	}

	public static @NonNull CommandSourceStack of(@NonNull CommandSender sender, @Nullable Location location) {
		return new CommandSourceStack(sender, location);
	}

	public static @NonNull CommandSourceStack of(@NonNull CommandSender sender, @Nullable Entity executor, @Nullable Location location) {
		return new CommandSourceStack(sender, executor, location);
	}
}
