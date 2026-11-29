package net.fab3F.bot.commands.music;

import dev.arbjerg.lavalink.client.player.Track;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.fab3F.ConfigWorker;
import net.fab3F.bot.commandTypes.ServerMusicCommand;
import net.fab3F.bot.music.*;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.util.Date;
import java.util.Objects;

public class TrackInfoMusicCmd extends ServerMusicCommand {
    public TrackInfoMusicCmd(MusicHandler musicHandler) {
        super(musicHandler);
    }

    @Override
    protected boolean performServerCommand(@NonNull SlashCommandInteractionEvent e, @NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member) {
        // check vc
        if (!VoiceHelper.joinHelper(member, guild.getSelfMember(), e.getJDA(), false)) {
            return false;
        }

        GuildMusicHandler handler = this.musicHandler.getGuildMusicHandlerIfPresent(guild.getIdLong());
        if (handler == null) {
            LoggerFactory.getLogger(ConfigWorker.class).info("Skip-Command cancelled, Bot was in Channel but there was no GuildMusicHandler assigned!");
            e.reply("Es ist ein interner Fehler aufgetreten.").setEphemeral(true).queue();
            return true;
        }

        TrackScheduler scheduler = handler.getScheduler();
        Track last = scheduler.getLastTrack();
        if (last == null) {
            return false;
        }

        e.deferReply().queue();

        EmbedBuilder eb = TrackInfoMusicCmd.basicInfoEmbed(last.getInfo().getTitle(), last.getInfo().getUri(), last.getUserData(CustomTrackData.class).userId(), guild, last.getInfo().getArtworkUrl(), this.cmdName());

        eb.addField("Uploader", "**`" + setEmptyString(last.getInfo().getAuthor()) + "`**", true);
        eb.addField("Länge", "**`" + MusicHandler.calcDuration(last.getInfo().getLength()) + "`**", true);
        eb.addField("Lautstärke", "**`" + handler.getVolume() + "`**", true);

        e.getHook().sendMessageEmbeds(eb.build()).queue();

        return true;
    }

    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.VOICE_NORMAL;
    }

    @Override
    public String getFurtherUsage() {
        return "Um diesen Befehl auszuführen, musst du dich im selben Sprachkanal wie der Bot befinden.\n" +
                "Um diesen Befehl auszuführen, muss gerade ein Song abgespielt werden.";
    }

    @Override
    public @NonNull String getDescription() {
        return "Informationen zu dem Lied, welches gerade abgespielt wird";
    }

    public static EmbedBuilder basicInfoEmbed(@Nullable String title, @Nullable String uri, long userId, @NonNull Guild guild, @Nullable String thumbUrl, @NonNull String cmdName) {
        String description;
        if (userId == AudioLoader.AUTOPLAY_USER_ID) {
            description = "Dieser Song wurde von YouTube Autoplay ausgewählt.";
        } else {
            try {
                description = "Hinzugefügt von: " + Objects.requireNonNull(guild.getMemberById(userId)).getAsMention();
            } catch (NullPointerException ex) {
                // If user id is invalid
                description = "Bestimmt ein wunderbarer Song";
            }
        }
        EmbedBuilder eb = new EmbedBuilder();
        eb.setAuthor("Jetzt spielt");
        eb.setColor(Color.MAGENTA);
        eb.setTitle("**" + setEmptyString(title) + "**", setEmptyString(uri));
        eb.setDescription(description);
        if (thumbUrl != null) {
            eb.setThumbnail(thumbUrl);
        }
        eb.setFooter(String.format("Befehl '/%s'", cmdName));
        eb.setTimestamp(new Date().toInstant());
        return eb;
    }

    @NonNull
    public static String setEmptyString(@Nullable String string) {
        return (string == null || string.isBlank()) ? "Unknown" : string;
    }
}
