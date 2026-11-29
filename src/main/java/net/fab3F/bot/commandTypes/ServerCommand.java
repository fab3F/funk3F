package net.fab3F.bot.commandTypes;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;

public abstract class ServerCommand extends MySlashCommand {
    @Override
    protected final boolean performCommand(@NonNull SlashCommandInteractionEvent event, @NonNull OptionContext optionContext) {
        Guild guild = event.getGuild();
        Member member = event.getMember();
        if (guild == null || member == null) {
            return false;
        }
        return performServerCommand(event, optionContext, guild, member);
    }

    protected abstract boolean performServerCommand(@NonNull SlashCommandInteractionEvent event, MySlashCommand.@NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member);

    // Override normal cmds
    @Override
    public final boolean isOnlyForServer() {
        return true;
    }

    @Override
    @NonNull
    public PermissionGroup getBotPermission() {
        return PermissionGroup.BOT_TEXT;
    }

    @Override
    @NonNull
    public String getDescription() {
        return cmdName() + "-Serverbefehl";
    }

}