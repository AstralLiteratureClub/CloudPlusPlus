package bet.astral.cloudplusplus.command;

import bet.astral.cloudplusplus.CommandRegisterer;
import bet.astral.cloudplusplus.Confirmable;
import bet.astral.messenger.v2.delay.Delay;
import bet.astral.messenger.v2.task.IDelayedTask;
import bet.astral.messenger.v2.task.ITask;
import org.incendo.cloud.CommandManager;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class CPPConfirmableCommand<C> extends CPPCommand<C> implements Confirmable<C> {
	private final Map<C, Confirm<C>> pendingConfirmations = new HashMap<>();

	public CPPConfirmableCommand(CommandRegisterer<C> registerer, CommandManager<C> commandManager) {
		super(registerer, commandManager);
	}

	@Override
	public boolean hasRequestPending(C sender) {
		Confirm<C> pending = pendingConfirmations.get(sender);
		return pending != null && !pending.task.isCanceled();
	}

	@Override
	public boolean tryConfirm(C sender) {
		// Map.remove returns the value previously associated with the key
		Confirm<C> confirm = pendingConfirmations.remove(sender);

		if (confirm != null && !confirm.task.isCanceled()) {
			confirm.task.cancel();
			confirm.acceptConsumer.accept(sender);
			return true;
		}
		return false;
	}

	/**
	 * Optional: Call this if the player explicitly denies the action (e.g., /cancel)
	 */
	public boolean tryDeny(C sender) {
		Confirm<C> confirm = pendingConfirmations.remove(sender);

		if (confirm != null && !confirm.task.isCanceled()) {
			confirm.task.cancel();
			confirm.deniedConsumer.accept(sender);
			return true;
		}
		return false;
	}

	@Override
	public void requestConfirm(C sender, Delay delay, Consumer<C> acceptedConsumer, Consumer<C> deniedConsumer, Consumer<C> timeRanOutConsumer) {
		// Prevent leaks: If they already had a pending request, cancel it before overwriting
		Confirm<C> oldConfirm = pendingConfirmations.remove(sender);
		if (oldConfirm != null && oldConfirm.task != null) {
			oldConfirm.task.cancel();
		}

		// Create the new confirmation state
		Confirm<C> confirm = new Confirm<>(acceptedConsumer, deniedConsumer, timeRanOutConsumer);
		pendingConfirmations.put(sender, confirm);

		// Schedule the expiration task
		IDelayedTask delayTask = messenger.convertReceiver(sender).getScheduler().runLater((task) -> {
			if (task.isCanceled()) {
				return;
			}
			// Atomically remove only if the current mapping is still THIS specific confirmation
			if (pendingConfirmations.remove(sender, confirm)) {
				confirm.timeRanOutConsumer.accept(sender);
			}
		}, delay);

		confirm.task = delayTask;
	}

	// Inner state representation
	static class Confirm<C> {
		private ITask task = null;
		private final Consumer<C> acceptConsumer;
		private final Consumer<C> deniedConsumer;
		private final Consumer<C> timeRanOutConsumer;

		public Confirm(Consumer<C> acceptConsumer, Consumer<C> deniedConsumer, Consumer<C> timeRanOutConsumer) {
			this.acceptConsumer = acceptConsumer;
			this.deniedConsumer = deniedConsumer;
			this.timeRanOutConsumer = timeRanOutConsumer;
		}
	}
}