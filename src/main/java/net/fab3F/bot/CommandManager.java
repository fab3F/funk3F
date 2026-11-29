package net.fab3F.bot;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.SlashCommandData;
import net.fab3F.ConfigWorker;
import net.fab3F.bot.commandTypes.MySlashCommand;
import net.fab3F.bot.commands.music.*;
import net.fab3F.bot.commands.ConfigCmd;
import net.fab3F.bot.commands.PingCmd;
import net.fab3F.bot.music.MusicHandler;
import net.fab3F.bot.perm.PermissionGroup;
import net.fab3F.bot.perm.PermissionWorker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CommandManager {

    public ConcurrentHashMap<String, MySlashCommand> commands;

    private final ConfigWorker cw;

    private final Logger logger = LoggerFactory.getLogger(CommandManager.class);

    public CommandManager(ConfigWorker cw, MusicHandler mH) {

        this.commands = new ConcurrentHashMap<>();
        this.cw = cw;

        this.commands.put("ping", new PingCmd());
        //this.commands.put("help", new HelpCmd());
        this.commands.put("config", new ConfigCmd(cw));
        //this.commands.put("clear", new ClearCmd());

        this.commands.put("play", new PlayMusicCmd(mH));
        this.commands.put("playnow", new PlaynowMusicCmd(mH));

        //this.commands.put("pause", new PauseMusicCmd());
        //this.commands.put("continue", new ContinueMusicCmd());
        //this.commands.put("resume", new ContinueMusicCmd());

        this.commands.put("queue", new QueueMusicCmd(mH));
        //this.commands.put("clearqueue", new ClearQueueMusicCmd());

        //this.commands.put("repeat", new RepeatMusicCmd());
        this.commands.put("skip", new SkipMusicCmd(mH));
        this.commands.put("stop", new StopMusicCmd(mH));
        this.commands.put("leave", new StopMusicCmd(mH));
        this.commands.put("trackinfo", new TrackInfoMusicCmd(mH));
        this.commands.put("volume", new VolumeMusicCmd(mH));
        //this.commands.put("bassboost", new BassBoostMusicCmd());
        this.commands.put("autoplay", new AutoplayMusicCmd(mH));
    }

    public void perform(SlashCommandInteractionEvent e) {
        String cmdName = e.getName();
        MySlashCommand cmd = this.commands.get(cmdName);

        if (cmd == null) {
            e.reply("Dieser Befehl ist leider nicht verfügbar!").setEphemeral(true).queue();
            return;
        }

        // server cmd used in DMs
        if (cmd.isOnlyForServer() && (!e.isFromGuild() || e.getGuild() == null)) {
            e.reply("Dieser Befehl muss auf einem Server ausgeführt werden.").setEphemeral(true).queue();
            return;
        }

        // if cmd was in server
        if (e.isFromGuild()) {
            if (e.getGuild() == null || e.getMember() == null) { // e.getMember ist für DM-Befehle immer null
                e.reply("Ein unbekannter Fehler ist aufgetreten.").setEphemeral(true).queue();
                return;
            }

            PermissionGroup neededBotPerm = cmd.getBotPermission();
            String permCheck1 = PermissionWorker.hasPermission(e.getGuild().getSelfMember(), neededBotPerm);
            if (!permCheck1.equals("_TRUE_")) {
                e.reply("Mir fehlt die Berechtigungen:\n" + permCheck1.replaceFirst("_FALSE_", "")).setEphemeral(true).queue();
                return;
            }

            PermissionGroup neededUserPerm = cmd.getUserPermission();
            String permCheck2 = PermissionWorker.hasPermission(e.getMember(), neededUserPerm);
            if (!permCheck2.equals("_TRUE_") && !cw.readBotConfig(false).getAdminIds().contains(e.getUser().getId())) {
                e.reply("Um diesen Befehl auszuführen ist folgende Berechtigungsgruppe erforderlich:\n" +
                        neededUserPerm.name() + " - " + neededUserPerm.getDescription() + "\n" +
                        "Folgende Berechtigung(en) fehlen dir: " + permCheck2.replaceFirst("_FALSE_", "")).setEphemeral(true).queue();
                return;
            }

            //Check ob der Bot in diesem Kanal Nachrichten senden kann (da evtl. privater Kanal)
            if (!e.getChannel().canTalk()) {
                e.reply("Ich kann in diesem Kanal keine Nachrichten senden, sondern nur auf Befehle wie diesen hier antworten. Dies kann zum Beispiel daran liegen, dass dies ein privater Kanal ist.\n" +
                        "Oft ist es aber erforderlich, dass ich noch zusätzliche Nachrichten senden kann. Deshalb muss dieser Befehl in einem anderen Kanal ausgeführt werden oder ich brauche Zugriff auf diesen Kanal. " +
                        "Dazu kannst du (bzw. ein Admin) entweder meiner Rolle Zugriff auf diesen Kanal geben oder mich direkt zu diesem Kanal hinzufügen.").setEphemeral(true).queue();
                return;
            }
        }

        if (!cmd.startCommand(e)) {
            try {
                String usage = getUsage(cmd, cmdName);
                if (e.isAcknowledged()) {
                    e.getHook().sendMessage(usage).queue();
                } else {
                    e.reply(usage).setEphemeral(true).queue();
                }
            } catch (Exception ex) {
                logger.error("10: Bei der Ausführung eines Befehls ist ein unbekannter Fehler aufgetreten: {}\nChannel: {}\nFehlermeldung: {}", e.getCommandString(), e.getChannel().getName(), ex.getMessage());
            }
        }
    }

    private String getUsage(MySlashCommand cmd, String cmdName) {
        StringBuilder usage = new StringBuilder("Benutze `/");
        usage.append(cmd.cmdName().replace("{cmdName}", cmdName));
        if (!cmd.getOptions().isEmpty()) {
            for (MySlashCommand.Option option : cmd.getOptions()) {
                usage.append(" <").append(option.name()).append(">");
            }
        }
        usage.append("`");
        String s;
        if ((s = cmd.getFurtherUsage()) != null) {
            usage.append("\n").append(s);
        }
        return usage.toString();
    }

    public void updateCommands(JDA jda) {
        SlashCommandData[] commandData = new SlashCommandData[this.commands.size()];
        int i = 0;
        for (Map.Entry<String, MySlashCommand> entry : this.commands.entrySet()) {
            String cmdName = entry.getKey();
            MySlashCommand cmd = entry.getValue();
            cmd.setCmdName(cmd.cmdName().replace("{cmdName}", cmdName));
            SlashCommandData slashCommandData = Commands.slash(cmd.cmdName(), cmd.getDescription());
            if (!cmd.getOptions().isEmpty()) {
                for (MySlashCommand.Option option : cmd.getOptions()) {
                    slashCommandData = slashCommandData.addOption(option.type(), option.name().toLowerCase(Locale.ROOT), option.description().replace("{cmdName}", cmdName), option.required());
                }
            }
            commandData[i++] = slashCommandData;
        }

        jda.updateCommands().addCommands(commandData).queue();
    }
}