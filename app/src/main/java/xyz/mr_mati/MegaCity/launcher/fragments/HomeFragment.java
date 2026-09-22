package xyz.mr_mati.MegaCity.launcher.fragments;

import android.content.Intent;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import com.joom.paranoid.Obfuscate;
import xyz.mr_mati.MegaCity.R;
import xyz.mr_mati.MegaCity.launcher.MainActivity;
import xyz.mr_mati.MegaCity.launcher.util.ButtonAnimator;
@Obfuscate
public class HomeFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        ((MainActivity)getActivity()).hideKeyboard(getActivity());

        ImageView yt_image = (ImageView) view.findViewById(R.id.youtube_logo);
        yt_image.setOnTouchListener(new ButtonAnimator(getContext(), yt_image));
        yt_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse("https://bit.ly/x1y2z_yt"));
                startActivity(link);
            }
        });

        ImageView discord_image = (ImageView) view.findViewById(R.id.discord_logo);
        discord_image.setOnTouchListener(new ButtonAnimator(getContext(), discord_image));
        discord_image.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse("https://discord.gg/jvKM7HR3Dc"));
                startActivity(link);
            }
        });

        ImageView internet_logo = (ImageView) view.findViewById(R.id.internet_button);
        internet_logo.setOnTouchListener(new ButtonAnimator(getContext(), internet_logo));
        internet_logo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent link = new Intent(Intent.ACTION_VIEW, Uri.parse("https://samp-mobile.shop"));
                startActivity(link);
            }
        });

        android.widget.Button startButton = view.findViewById(R.id.start_game_button);
        if (startButton != null) {
            startButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    java.io.File file = new java.io.File("/storage/emulated/0/GTA/SAMP/settings.ini");
                    try {
                        if (!file.exists()) {
                            file.getParentFile().mkdirs();
                            file.createNewFile();
                        }
                        org.ini4j.Wini wini = new org.ini4j.Wini(file);
                        wini.put("client", "host", "5.42.223.2");
                        wini.put("client", "port", 7777);
                        wini.store();
                    } catch (java.io.IOException e) {
                        e.printStackTrace();
                    }

                    java.io.File file1 = new java.io.File("/storage/emulated/0/GTA/Text/american.dxt");
                    if (!file1.exists()) {
                        java.io.File file2 = new java.io.File("/storage/emulated/0/GTA/Textures/fonts/RussianFont.png");
                        if (!file2.exists()) {
                            android.widget.Toast.makeText(getActivity(), "Some important files in your modified data are missing, such as \"Text\" and \"Textures\" Please, fix it and after try again.", android.widget.Toast.LENGTH_LONG).show();
                            return;
                        }
                    }

                    getActivity().startActivity(new Intent(getActivity(), xyz.mr_mati.MegaCity.game.SAMP.class));
                    getActivity().finish();
                }
            });
        }

        return view;
    }
}

