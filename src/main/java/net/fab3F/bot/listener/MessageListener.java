package net.fab3F.bot.listener;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.fab3F.ConfigWorker;
import net.fab3F.Main;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MessageListener extends ListenerAdapter {

    private final Logger logger = LoggerFactory.getLogger(MessageListener.class);
    private final ConfigWorker cw;

    public MessageListener(ConfigWorker cw) {
        this.cw = cw;
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (!event.isFromGuild()) return;

        if (cw.readBotConfig(false).getAdminIds().contains(event.getAuthor().getId())) {
            String msg = event.getMessage().getContentDisplay();
            String[] parts = msg.split(" ");
            if (parts.length <= 1)
                return;

            if (msg.startsWith("shutdown")) {
                logger.info("Shutdown recieved: {}", msg);
                String id = parts[1];
                if (id.equals(event.getGuild().getSelfMember().getId())) {
                    event.getChannel().sendMessage("Shutdown!").queue(
                            ok -> Main.exit(Main.ExitCode.EXIT_OK),
                            err -> Main.exit(Main.ExitCode.EXIT_OK));
                }
            } else if (msg.startsWith("restart")) {
                logger.info("Restart recieved: {}", msg);
                String id = parts[1];
                if (id.equals(event.getGuild().getSelfMember().getId())) {
                    event.getChannel().sendMessage("Restarting!").queue();
                    Main.restart();
                }
            } else if (msg.startsWith("reload")) {
                logger.info("Reload recieved: {}", msg);
                String id = parts[1];
                if (id.equals(event.getGuild().getSelfMember().getId())) {
                    event.getChannel().sendMessage("Reloading Bot Config! Not everything (like bot token) will be reloaded and requires restart.").queue();
                    Main.reloadBotConfig();
                }
            }
        }
    }

}
