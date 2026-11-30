package bet.astral.cloudplusplus.minecraft.paper.mapper;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommandSourceStackToCommandSenderMapperTest {

	@Test
	@DisplayName("map prefers executor when preferExecutor is true and executor is present")
	void testMapPrefersExecutor() {
		CommandSourceStackToCommandSenderMapper mapper = CommandSourceStackToCommandSenderMapper.preferringExecutor();
		CommandSender sender = mock(CommandSender.class);
		Player executor = mock(Player.class);
		io.papermc.paper.command.brigadier.CommandSourceStack stack = mock(io.papermc.paper.command.brigadier.CommandSourceStack.class);

		when(stack.getSender()).thenReturn(sender);
		when(stack.getExecutor()).thenReturn(executor);

		CommandSender result = mapper.map(stack);
		assertSame(executor, result);
	}

	@Test
	@DisplayName("map falls back to sender when executor is null")
	void testMapFallbackToSenderWhenExecutorNull() {
		CommandSourceStackToCommandSenderMapper mapper = CommandSourceStackToCommandSenderMapper.preferringExecutor();
		CommandSender sender = mock(CommandSender.class);
		io.papermc.paper.command.brigadier.CommandSourceStack stack = mock(io.papermc.paper.command.brigadier.CommandSourceStack.class);

		when(stack.getSender()).thenReturn(sender);
		when(stack.getExecutor()).thenReturn(null);

		CommandSender result = mapper.map(stack);
		assertSame(sender, result);
	}

	@Test
	@DisplayName("map uses sender when preferExecutor is false")
	void testMapUsesSenderWhenPreferExecutorFalse() {
		CommandSourceStackToCommandSenderMapper mapper = CommandSourceStackToCommandSenderMapper.preferringSender();
		CommandSender sender = mock(CommandSender.class);
		Player executor = mock(Player.class);
		io.papermc.paper.command.brigadier.CommandSourceStack stack = mock(io.papermc.paper.command.brigadier.CommandSourceStack.class);

		when(stack.getSender()).thenReturn(sender);
		when(stack.getExecutor()).thenReturn(executor);

		CommandSender result = mapper.map(stack);
		assertSame(sender, result);
	}

	@Test
	@DisplayName("reverse returns the original cached CommandSourceStack if previously mapped")
	void testReverseReturnsCachedOriginalStack() {
		CommandSourceStackToCommandSenderMapper mapper = new CommandSourceStackToCommandSenderMapper();
		CommandSender sender = mock(CommandSender.class);
		io.papermc.paper.command.brigadier.CommandSourceStack originalStack = mock(io.papermc.paper.command.brigadier.CommandSourceStack.class);

		when(originalStack.getSender()).thenReturn(sender);
		when(originalStack.getExecutor()).thenReturn(null);

		CommandSender mappedSender = mapper.map(originalStack);
		assertSame(sender, mappedSender);

		io.papermc.paper.command.brigadier.CommandSourceStack reversed = mapper.reverse(mappedSender);
		assertSame(originalStack, reversed);
		assertSame(originalStack, mapper.getCachedSourceStack(mappedSender));
	}

	@Test
	@DisplayName("reverse creates fallback SimpleCommandSourceStack if not cached")
	void testReverseCreatesFallbackWhenNotCached() {
		CommandSourceStackToCommandSenderMapper mapper = new CommandSourceStackToCommandSenderMapper();
		CommandSender sender = mock(CommandSender.class);

		assertNull(mapper.getCachedSourceStack(sender));

		io.papermc.paper.command.brigadier.CommandSourceStack reversed = mapper.reverse(sender);
		assertNotNull(reversed);
		assertSame(sender, reversed.getSender());
		assertNotNull(reversed.getLocation());
	}

	@Test
	@DisplayName("null safety checks for map and reverse")
	void testNullSafety() {
		CommandSourceStackToCommandSenderMapper mapper = CommandSourceStackToCommandSenderMapper.create();
		assertThrows(NullPointerException.class, () -> mapper.map(null));
		assertThrows(NullPointerException.class, () -> mapper.reverse(null));
	}
}
