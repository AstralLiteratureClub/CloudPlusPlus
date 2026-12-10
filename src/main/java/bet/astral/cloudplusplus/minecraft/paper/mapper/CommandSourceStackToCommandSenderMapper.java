package bet.astral.cloudplusplus.minecraft.paper.mapper;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.incendo.cloud.SenderMapper;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Maps Paper Brigadier's native {@link CommandSourceStack} to Bukkit's {@link CommandSender}
 * and vice-versa for the Cloud command framework.
 */
public class CommandSourceStackToCommandSenderMapper implements SenderMapper<CommandSourceStack, CommandSender> {
	public static final CommandSourceStackToCommandSenderMapper INSTANCE = new CommandSourceStackToCommandSenderMapper();

	/**
	 * Thread-safe, short-lived cache associating {@link CommandSender} with their latest {@link CommandSourceStack}.
	 * Entries expire shortly after write so disconnected players are never retained indefinitely.
	 */
	private final Cache<CommandSender, CommandSourceStack> sourceStackMap = CacheBuilder.newBuilder()
			.weakKeys()
			.weakValues()
			.expireAfterWrite(10, TimeUnit.SECONDS)
			.concurrencyLevel(4)
			.build();

	private final boolean preferExecutor;

	public CommandSourceStackToCommandSenderMapper() {
		this(true);
	}

	public CommandSourceStackToCommandSenderMapper(boolean preferExecutor) {
		this.preferExecutor = preferExecutor;
	}

	public static @NonNull CommandSourceStackToCommandSenderMapper create() {
		return new CommandSourceStackToCommandSenderMapper(true);
	}

	public static @NonNull CommandSourceStackToCommandSenderMapper preferringExecutor() {
		return INSTANCE;
	}

	public static @NonNull CommandSourceStackToCommandSenderMapper preferringSender() {
		return new CommandSourceStackToCommandSenderMapper(false);
	}

	public boolean isPreferExecutor() {
		return preferExecutor;
	}

	@Override
	public @NonNull CommandSender map(@NonNull CommandSourceStack base) {
		Objects.requireNonNull(base, "CommandSourceStack cannot be null");
		CommandSender sender;
		if (preferExecutor && base.getExecutor() != null) {
			sender = base.getExecutor();
		} else {
			sender = base.getSender();
		}
		if (sender != null) {
			sourceStackMap.put(sender, base);
			return sender;
		}
		return NullSourceStack.INSTANCE.getSender();
	}

	@Override
	public @NonNull CommandSourceStack reverse(@NonNull CommandSender mapped) {
		Objects.requireNonNull(mapped, "CommandSender cannot be null");
		CommandSourceStack cached = sourceStackMap.getIfPresent(mapped);
		if (cached != null) {
			return cached;
		}
		return new SimpleCommandSourceStack(mapped);
	}

	/**
	 * Retrieves the cached {@link CommandSourceStack} for the given sender if present.
	 *
	 * @param sender the command sender
	 * @return the cached stack, or null if not cached
	 */
	public @Nullable CommandSourceStack getCachedSourceStack(@NonNull CommandSender sender) {
		return sourceStackMap.getIfPresent(sender);
	}

	/**
	 * Retrieves the {@link CommandSourceStack} for the given sender, returning cached or creating a new fallback stack.
	 *
	 * @param sender the command sender
	 * @return the command source stack
	 */
	public @NonNull CommandSourceStack getSourceStack(@NonNull CommandSender sender) {
		return reverse(sender);
	}
}
