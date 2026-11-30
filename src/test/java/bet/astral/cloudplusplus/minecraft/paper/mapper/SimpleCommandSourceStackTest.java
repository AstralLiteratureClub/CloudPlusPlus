package bet.astral.cloudplusplus.minecraft.paper.mapper;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SimpleCommandSourceStackTest {

	@Test
	@DisplayName("constructor with sender automatically detects Entity as executor")
	void testEntitySender() {
		Entity entity = mock(Entity.class);
		Location loc = new Location(null, 10, 20, 30);
		when(entity.getLocation()).thenReturn(loc);

		SimpleCommandSourceStack stack = new SimpleCommandSourceStack(entity);
		assertSame(entity, stack.getSender());
		assertSame(entity, stack.getExecutor());
		assertEquals(loc, stack.getLocation());
	}

	@Test
	@DisplayName("custom location is prioritized and cloned")
	void testCustomLocationCloned() {
		CommandSender sender = mock(CommandSender.class);
		Location loc = new Location(null, 1, 2, 3);

		SimpleCommandSourceStack stack = new SimpleCommandSourceStack(sender, loc);
		assertEquals(loc, stack.getLocation());
		assertNotSame(loc, stack.getLocation()); // Cloned!
	}

	@Test
	@DisplayName("BlockCommandSender location is correctly retrieved")
	void testBlockCommandSenderLocation() {
		BlockCommandSender blockSender = mock(BlockCommandSender.class);
		Block block = mock(Block.class);
		Location loc = new Location(null, 100, 64, -200);

		when(blockSender.getBlock()).thenReturn(block);
		when(block.getLocation()).thenReturn(loc);

		SimpleCommandSourceStack stack = new SimpleCommandSourceStack(blockSender);
		assertEquals(loc, stack.getLocation());
	}

	@Test
	@DisplayName("fallback location is never null")
	void testFallbackLocationNonNull() {
		CommandSender sender = mock(CommandSender.class);
		SimpleCommandSourceStack stack = new SimpleCommandSourceStack(sender);

		assertNotNull(stack.getLocation());
		assertNull(stack.getExecutor());
		assertSame(sender, stack.getSender());
	}

	@Test
	@DisplayName("CommandSourceStack subclass works as drop-in replacement")
	void testCommandSourceStackSubclass() {
		Entity entity = mock(Entity.class);
		Location loc = new Location(null, 5, 10, 15);
		when(entity.getLocation()).thenReturn(loc);

		CommandSourceStack stack = new CommandSourceStack(entity);
		assertSame(entity, stack.getSender());
		assertSame(entity, stack.getExecutor());
		assertEquals(loc, stack.getLocation());
	}

	@Test
	@DisplayName("NullSourceStack does not throw ExceptionInInitializerError and has non-null sender/location")
	void testNullSourceStackSafe() {
		assertDoesNotThrow(() -> {
			NullSourceStack stack = NullSourceStack.INSTANCE;
			assertNotNull(stack.getSender());
			assertNotNull(stack.getLocation());
			assertNull(stack.getExecutor());
		});
	}
}
