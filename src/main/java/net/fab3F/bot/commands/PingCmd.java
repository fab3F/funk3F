package net.fab3F.bot.commands;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.fab3F.bot.commandTypes.MySlashCommand;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;

public class PingCmd extends MySlashCommand {
    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.TEXT_NORMAL;
    }

    @Override
    public @NonNull PermissionGroup getBotPermission() {
        return PermissionGroup.BOT_TEXT;
    }

    @Override
    public @NonNull String getDescription() {
        return "Berechne den Ping des Bots";
    }

    @Override
    public @NonNull String cmdName() {
        return "ping";
    }

    @Override
    public boolean performCommand(@NonNull SlashCommandInteractionEvent event, @NonNull OptionContext optionContext) {
        long time = System.currentTimeMillis();
        event.reply("Berechne Ping...").queue(hook -> {
            long restPing = System.currentTimeMillis() - time;
            long gatewayPing = event.getJDA().getGatewayPing();

            hook.editOriginal(String.format(
                    """
                            Pong! <:table_tennis:944546187724345454>
                            - **Gateway-Ping:** `%dms`
                            - **API-Latenz:** `%dms`""",
                    gatewayPing, restPing
            )).queue();
        });
        return true;
    }
}
