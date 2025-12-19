package com.example.myapplication;

import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MusicPlayer";
    private MediaPlayer mediaPlayer;
    private ImageButton playPauseButton;
    private ImageView playPauseButtonSmall;
    private SeekBar seekBar;
    private TextView currentTime, totalTime;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isPlaying = false;
    private boolean isPrepared = false;

    private final Runnable updateSeekBarTask = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPlaying && isPrepared) {
                try {
                    int currentPosition = mediaPlayer.getCurrentPosition();
                    int duration = mediaPlayer.getDuration();

                    seekBar.setProgress(currentPosition);
                    currentTime.setText(formatTime(currentPosition));

                    // Если трек закончился
                    if (currentPosition >= duration && duration > 0) {
                        isPlaying = false;
                        updatePlayPauseIcons();
                        mediaPlayer.seekTo(0);
                        seekBar.setProgress(0);
                        currentTime.setText(formatTime(0));
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error updating seekbar", e);
                }
            }
            handler.postDelayed(this, 100);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация элементов плеера
        playPauseButton = findViewById(R.id.playPauseButton);
        playPauseButtonSmall = findViewById(R.id.playPauseButtonSmall);
        ImageButton prevButton = findViewById(R.id.prevButton);
        ImageButton nextButton = findViewById(R.id.nextButton);
        seekBar = findViewById(R.id.seekBar);
        currentTime = findViewById(R.id.currentTime);
        totalTime = findViewById(R.id.totalTime);

        // Инициализация медиаплеера
        initializeMediaPlayer();

        // Настройка SeekBar - временно отключаем
        seekBar.setEnabled(false);

        // Обработчики кнопок с лямбда-выражениями
        View.OnClickListener playPauseListener = v -> togglePlayPause();

        playPauseButton.setOnClickListener(playPauseListener);
        playPauseButtonSmall.setOnClickListener(playPauseListener);

        prevButton.setOnClickListener(v -> {
            if (mediaPlayer != null && isPrepared) {
                mediaPlayer.seekTo(0);
                seekBar.setProgress(0);
                currentTime.setText(formatTime(0));
            }
        });

        nextButton.setOnClickListener(v -> {
            if (mediaPlayer != null && isPrepared) {
                int duration = mediaPlayer.getDuration();
                mediaPlayer.seekTo(duration);
                seekBar.setProgress(duration);
                currentTime.setText(formatTime(duration));
                // Если воспроизведение было, останавливаем
                if (isPlaying) {
                    isPlaying = false;
                    updatePlayPauseIcons();
                }
            }
        });

        // Обработчик SeekBar
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null && isPrepared) {
                    mediaPlayer.seekTo(progress);
                    currentTime.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Не требуется
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                // Не требуется
            }
        });

        // Запуск обновления SeekBar
        handler.post(updateSeekBarTask);
    }

    private void initializeMediaPlayer() {
        try {
            // Создаем MediaPlayer
            mediaPlayer = new MediaPlayer();

            // Установка слушателя для подготовки
            mediaPlayer.setOnPreparedListener(mp -> {
                isPrepared = true;
                int duration = mp.getDuration();
                totalTime.setText(formatTime(duration));
                seekBar.setMax(duration);
                seekBar.setEnabled(true);
                Log.d(TAG, "MediaPlayer prepared, duration: " + duration + "ms");
            });

            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                Log.e(TAG, "MediaPlayer error: " + what + ", extra: " + extra);
                isPrepared = false;
                seekBar.setEnabled(false);
                return false;
            });

            mediaPlayer.setOnCompletionListener(mp -> {
                isPlaying = false;
                updatePlayPauseIcons();
                seekBar.setProgress(0);
                currentTime.setText(formatTime(0));
            });

            // ЗАМЕНИТЕ ЭТОТ URL НА ВАШ АУДИОФАЙЛ ИЛИ ИСПОЛЬЗУЙТЕ ЛОКАЛЬНЫЙ ФАЙЛ
            // Вариант 1: Тестовый аудио из интернета
            //String audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3";

            // Вариант 2: Из raw ресурсов (раскомментируйте и поместите файл в res/raw/)
            Uri audioUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.song);
            mediaPlayer.setDataSource(this, audioUri);

            // Вариант 3: Локальный файл (тестовый)
            // Создаем временный MediaPlayer для тестирования UI
            //mediaPlayer.setDataSource(audioUrl);

            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            Log.e(TAG, "Error initializing MediaPlayer", e);

            // Заглушка для тестирования UI без реального аудио
            setupMockPlayer();
        }
    }

    private void setupMockPlayer() {
        // Создаем мок-плеер для тестирования UI
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.song);
            if (mediaPlayer != null) {
                isPrepared = true;
                int duration = mediaPlayer.getDuration();
                if (duration > 0) {
                    totalTime.setText(formatTime(duration));
                    seekBar.setMax(duration);
                } else {
                    // Если не удалось получить длительность, устанавливаем по умолчанию
                    totalTime.setText(formatTime(225000)); // 3:45
                    seekBar.setMax(225000);
                }
                seekBar.setEnabled(true);
                Log.d(TAG, "Mock player created successfully");
            } else {
                // Если не удалось создать MediaPlayer
                totalTime.setText(formatTime(225000));
                seekBar.setMax(225000);
                seekBar.setEnabled(true);
                isPrepared = true;
                Log.d(TAG, "Using UI mock without audio");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in mock setup", e);
            // Минимальная настройка для работы UI
            totalTime.setText(formatTime(225000));
            seekBar.setMax(225000);
            seekBar.setEnabled(true);
            isPrepared = true;
        }
    }

    private void togglePlayPause() {
        if (!isPrepared || mediaPlayer == null) {
            Log.d(TAG, "MediaPlayer not ready");
            return;
        }

        try {
            if (isPlaying) {
                mediaPlayer.pause();
            } else {
                mediaPlayer.start();
            }
            isPlaying = !isPlaying;
            updatePlayPauseIcons();

        } catch (Exception e) {
            Log.e(TAG, "Error toggling play/pause", e);
        }
    }

    private void updatePlayPauseIcons() {
        int iconResource = isPlaying ?
                android.R.drawable.ic_media_pause :
                android.R.drawable.ic_media_play;

        playPauseButton.setImageResource(iconResource);
        playPauseButtonSmall.setImageResource(iconResource);
    }

    private String formatTime(int milliseconds) {
        int seconds = milliseconds / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mediaPlayer != null && isPlaying) {
            mediaPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateSeekBarTask);

        if (mediaPlayer != null) {
            if (isPlaying) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}