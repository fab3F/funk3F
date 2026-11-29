package net.fab3F.bot.commands.music;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.fab3F.bot.commandTypes.ServerMusicCommand;
import net.fab3F.bot.music.MusicHandler;
import net.fab3F.bot.music.TrackScheduler;
import net.fab3F.bot.music.VoiceHelper;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;

public class AutoplayMusicCmd extends ServerMusicCommand {


    public AutoplayMusicCmd(MusicHandler musicHandler) {
        super(musicHandler);
    }

    @Override
    public boolean performServerCommand(@NonNull SlashCommandInteractionEvent e, @NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member) {
        // Join VC (or not)
        if (!VoiceHelper.joinHelper(member, guild.getSelfMember(), e.getJDA(), true)) {
            return false;
        }
        TrackScheduler scheduler = musicHandler.getOrCreateGuildMusicHandler(guild.getIdLong()).getScheduler();

        if (scheduler.isAutoplay()) {
            scheduler.stopAutoplay();
            e.reply("Autoplay wurde deaktiviert.").queue();
            return true;
        }

        scheduler.setAutoplay(true);
        scheduler.startAutoplay(e.getChannel().asTextChannel().getIdLong());
        e.reply("Autoplay wurde aktiviert. Nachdem die Wiedergabeliste abgespielt wurde, werden empfohlene Songs abgespielt.").queue();
        return true;
    }

    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.VOICE_ADVANCED;
    }

    @Override
    public String getFurtherUsage() {
        return "Um diesen Befehl auszuführen, musst du dich im selben Sprachkanal wie der Bot befinden, falls der Bot bereits in einem Sprachkanal ist.\n" +
                "Es können YouTube-Link, Spotify-Link sowie beliebige Suchbegriffe verwendet werden.";
    }

    @Override
    public @NonNull String getDescription() {
        return "Spiele automatisch weitere Songs ab, sobald die Wiedergabeliste leer ist oder höre aktuelle Charts!";
    }
}
