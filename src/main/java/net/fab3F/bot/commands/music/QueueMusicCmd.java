package net.fab3F.bot.commands.music;


import dev.arbjerg.lavalink.client.player.Track;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.fab3F.bot.commandTypes.ServerMusicCommand;
import net.fab3F.bot.music.*;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.util.List;

import static net.fab3F.bot.commands.music.TrackInfoMusicCmd.setEmptyString;

public class QueueMusicCmd extends ServerMusicCommand {
    public QueueMusicCmd(MusicHandler musicHandler) {
        super(musicHandler);
    }

    @Override
    public boolean performServerCommand(@NonNull SlashCommandInteractionEvent e, @NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member) {
        // check vc
        if (!VoiceHelper.joinHelper(member, guild.getSelfMember(), e.getJDA(), false)) {
            return false;
        }

        GuildMusicHandler handler = this.musicHandler.getGuildMusicHandlerIfPresent(guild.getIdLong());
        if (handler == null) {
            LoggerFactory.getLogger(QueueMusicCmd.class).info("Queue-Command cancelled, Bot was in Channel but there was no GuildMusicHandler assigned!");
            e.reply("Es ist ein interner Fehler aufgetreten.").setEphemeral(true).queue();
            return true;
        }

        TrackScheduler scheduler = handler.getScheduler();
        List<Track> queue = scheduler.getQueueSnapshot();
        Track last = scheduler.getLastTrack();

        if (last == null) {
            return false;
        }
        if (queue.isEmpty()) {
            e.reply("Die Wiedergabeliste ist leer.").setEphemeral(true).queue();
            return true;
        }

        int size = queue.size();
        EmbedBuilder eb = TrackInfoMusicCmd.basicInfoEmbed(last.getInfo().getTitle(), last.getInfo().getUri(), last.getUserData(CustomTrackData.class).userId(), guild, last.getInfo().getArtworkUrl(), this.cmdName());

        long length = 0L;
        for (Track t : queue) {
            if (!t.getInfo().isStream()) length += t.getInfo().getLength();
        }

        StringBuilder sb = new StringBuilder();
        int i = 1;
        for (Track track : queue.subList(0, Math.min(10, size))) {
            String title = setEmptyString(track.getInfo().getTitle());
            title = title.replace("[", "").replace("]", "");
            if (title.length() > 45) title = title.substring(0, 42) + "...";

            String url = "[" + title + "](" + setEmptyString(track.getInfo().getUri()) + ") `[" + MusicHandler.calcDuration(track.getInfo().getLength()) + "]`";

            if (sb.length() + url.length() + 12 < 1024) {
                sb.append("`").append(i).append(".` ").append(url).append("\n");
            } else {
                break;
            }
            i++;
        }
        eb.addField("Als nächstes:", sb.toString(), false);

        eb.addField("Gesamte Warteschlange", "`" + size + " Songs`", true);
        eb.addField("Gesamte Dauer", "`" + MusicHandler.calcDuration(length) + "`", true);

        e.replyEmbeds(eb.build()).queue();

        return true;
    }

    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.VOICE_NORMAL;
    }

    @Override
    public String getFurtherUsage() {
        return "Um diesen Befehl auszuführen, musst du dich im selben Sprachkanal wie der Bot befinden.\n" +
                "Die Wiedergabeliste darf nicht leer sein.";
    }

    @Override
    public @NonNull String getDescription() {
        return "Erhalte Informationen zur aktuellen Wiedergabeliste";
    }
}
