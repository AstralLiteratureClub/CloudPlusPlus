package bet.astral.cloudplusplus;


import bet.astral.cloudplusplus.annotations.Cloud;
import bet.astral.cloudplusplus.command.CPPCommand;
import bet.astral.messenger.v2.Messenger;
import bet.astral.messenger.v2.receiver.Receiver;
import io.github.classgraph.ClassGraph;
import io.github.classgraph.ClassInfoList;
import io.github.classgraph.ScanResult;
import org.incendo.cloud.CommandManager;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public interface CommandRegisterer<C> {
	ArrayList<CPPCommand<?>> commands = new ArrayList<>();
	CommandManager<C> getCommandManager();
	Logger getSlf4jLogger();
	Messenger getMessenger();
	Receiver convertToReceiver(@NotNull C c);

	boolean isDebug();

	default void registerCommands(List<String> packages){
		for (String subPackage : packages){
			registerCommands(subPackage);
		}
	}

	default void registerCommands(String... pkg) {
		Set<Class<?>> registeredClasses = new HashSet<>();
		for (String subPackage : pkg) {
			try (ScanResult scanResult = new ClassGraph()
					.enableClassLoaders(getClass().getClassLoader(), CommandRegisterer.class.getClassLoader(), Thread.currentThread().getContextClassLoader())
					.enableAnnotationInfo()
					.enableClassInfo().acceptPackages(subPackage).scan()) {
				ClassInfoList classInfo = scanResult.getClassesWithAnnotation(Cloud.class);
				List<String> classes = classInfo.getNames();
				for (String clazzName : classes) {
					try {
						Class<?> clazz = Class.forName(clazzName, true, getClass().getClassLoader());
						registerCommand(clazz);
						registeredClasses.add(clazz);
					} catch (Exception e) {
                        getSlf4jLogger().error("Failed to register command class {}", clazzName, e);
					}
				}
			} catch (Exception e) {
                getSlf4jLogger().error("Couldn't parse command package {}", subPackage, e);
			}
		}
	}

	default void registerCommand(Class<?> clazz) {
		if (isDebug()) {
			getSlf4jLogger().info("Registering command: " + clazz.getName());
		}
		/*
		 * This is the cloud command framework
		 */
		Constructor<?> constructor = null;
		try {
			constructor = getConstructor(clazz, this.getClass(), getCommandManager().getClass());
		} catch (NoSuchMethodException e) {
			throw new RuntimeException("Caught an exception while trying to register command class" + clazz.getName(), e);
		}
		try {
			constructor.setAccessible(true);
			CPPCommand<?> reload = (CPPCommand<?>) constructor.newInstance(this, getCommandManager());
			commands.add(reload);
			if (isDebug()) {
				getSlf4jLogger().info("Loaded cloud command: " + clazz.getName());
			}
		} catch (InvocationTargetException | InstantiationException |
		         IllegalAccessException e) {
			throw new RuntimeException("Tried to register command from class: "+ clazz.getName()+", but caught an exception.", e);
		}
	}


	default Constructor<?> getConstructor(Class<?> clazz, Class<?>... params) throws NoSuchMethodException {
		try {
			return clazz.getConstructor(params);
		} catch (NoSuchMethodException ignore) {
			return clazz.getDeclaredConstructor(params);
		}
	}
}
