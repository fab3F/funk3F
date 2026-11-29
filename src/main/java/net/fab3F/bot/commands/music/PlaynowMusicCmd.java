package net.fab3F.bot.commands.music;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.fab3F.bot.commandTypes.ServerMusicCommand;
import net.fab3F.bot.music.MusicHandler;
import net.fab3F.bot.music.VoiceHelper;
import net.fab3F.bot.perm.PermissionGroup;
import org.jspecify.annotations.NonNull;

import java.util.List;


public class PlaynowMusicCmd extends ServerMusicCommand {
    public PlaynowMusicCmd(MusicHandler musicHandler) {
        super(musicHandler);
    }

    @Override
    protected boolean performServerCommand(@NonNull SlashCommandInteractionEvent e, @NonNull OptionContext optionContext, @NonNull Guild guild, @NonNull Member member) {
        // Join VC (or not)
        if (!VoiceHelper.joinHelper(member, guild.getSelfMember(), e.getJDA(), true)) {
            return false;
        }

        final String identifier = optionContext.getRequired("title").getAsString();

        return musicHandler.addContent(identifier, e, true);
    }

    @Override
    public @NonNull PermissionGroup getUserPermission() {
        return PermissionGroup.VOICE_ADVANCED;
    }

    @Override
    public String getFurtherUsage() {
        return PlayMusicCmd.getFurtherUsageStatic;
    }

    @Override
    public @NonNull String getDescription() {
        return "Spiele einen Song sofort als nächsten ab (Nicht für Playlists verfügbar)";
    }

    @Override
    public @NonNull List<Option> getOptions() {
        return List.of(new Option(OptionType.STRING, "title", "Der Name oder die URL des Songs oder eine Spotify/YouTube Playlist", true));
    }

}
