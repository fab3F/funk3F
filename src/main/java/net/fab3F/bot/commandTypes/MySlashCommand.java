package net.fab3F.bot.commandTypes;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.*;

public abstract class MySlashCommand {
    public final boolean startCommand(@NonNull SlashCommandInteractionEvent event) {
        // check if required option is missing
        Map<String, OptionMapping> options = new HashMap<>(0);
        for (Option option : this.getOptions()) {
            String optionName = option.name();
            OptionMapping optionContent = event.getOption(optionName);
            if (option.required() && optionContent == null) {
                return false;
            }
            options.put(optionName, optionContent);
        }
        return performCommand(event, new OptionContext(options));
    }

    protected abstract boolean performCommand(@NonNull SlashCommandInteractionEvent event, @NonNull OptionContext optionContext);

    private String cmdName = "{cmdName}";

    @NonNull
    public String cmdName() {
        return cmdName;
    }

    public void setCmdName(String cmdName) {
        this.cmdName = cmdName;
    }

    @NonNull
    public String getDescription() {
        return cmdName() + "-Befehl";
    }

    @Nullable
    public String getFurtherUsage() {
        return null;
    }
    
    public boolean isOnlyForServer() {
        return false;
    }

    @NonNull
    public PermissionGroup getUserPermission() {
        return PermissionGroup.ADMIN;
    }

    @NonNull
    public PermissionGroup getBotPermission() {
        return PermissionGroup.BOT_ADMIN;
    }

    @NonNull
    public List<Option> getOptions() {
        return List.of();
    }

    public record Option(
            @NonNull OptionType type,
            @NonNull String name,
            @NonNull String description,
            boolean required
    ) {};

    public static class OptionContext {
        private final Map<String, OptionMapping> options;
        private final int size;
        public OptionContext(@NonNull Map<String, OptionMapping> options) {
            this.options = options;
            this.size = options.size();
        }

        @NonNull
        public OptionMapping getRequired(@NonNull String name) {
            return Objects.requireNonNull(options.get(name), "An required Option was requested, but its null! So this option has to be optional, because all required options are checked in MySlashCommand! Option name: " + name);
        }

        @Nullable
        public OptionMapping getOptional(@NonNull String name) {
            return options.get(name);
        }

        public int getSize() {
            return this.size;
        }
    }
}