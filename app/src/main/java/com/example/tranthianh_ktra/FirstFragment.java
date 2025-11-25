package com.example.tranthianh_ktra;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.tranthianh_ktra.databinding.FragmentFirstBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private int[] scores = {100, 100, 100};
    private boolean raceInProgress = false;
    private final List<ObjectAnimator> animators = new ArrayList<>();
    private int selectedAnimal = -1;
    private MediaPlayer mediaPlayer;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mediaPlayer = MediaPlayer.create(getContext(), R.raw.nhacnen);
        mediaPlayer.setLooping(true);
        mediaPlayer.start();

        updateScoreDisplay();

        CheckBox[] checkBoxes = {binding.checkbox1, binding.checkbox2, binding.checkbox3};
        for (int i = 0; i < checkBoxes.length; i++) {
            final int index = i;
            checkBoxes[i].setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedAnimal = index;
                    for (int j = 0; j < checkBoxes.length; j++) {
                        if (j != index) {
                            checkBoxes[j].setChecked(false);
                        }
                    }
                }
            });
        }

        binding.playButton.setOnClickListener(v -> {
            if (!raceInProgress) {
                if (selectedAnimal != -1) {
                    startRace();
                } else {
                    binding.resultText.setText("Vui lòng chọn một con vật");
                }
            }
        });
    }

    private void startRace() {
        raceInProgress = true;
        binding.playButton.setEnabled(false);
        binding.resultText.setText("");

        resetAnimalPositions();

        binding.animal1.post(() -> {
            int viewWidth = getView().getWidth();
            int endX1 = viewWidth - binding.animal1.getWidth();
            int endX2 = viewWidth - binding.animal2.getWidth();
            int endX3 = viewWidth - binding.animal3.getWidth();

            ImageView[] animals = {binding.animal1, binding.animal2, binding.animal3};
            int[] endPositions = {endX1, endX2, endX3};

            animators.clear();

            Random random = new Random();
            for (int i = 0; i < animals.length; i++) {
                ObjectAnimator animator = ObjectAnimator.ofFloat(animals[i], "translationX", 0f, endPositions[i]);
                animator.setDuration(random.nextInt(1000) + 2000); // Duration between 2-3 seconds
                animators.add(animator);
            }

            ObjectAnimator winnerAnimator = Collections.min(animators, Comparator.comparingLong(Animator::getDuration));

            winnerAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    super.onAnimationEnd(animation);
                    if (raceInProgress) {
                        handleRaceFinish();
                    }
                }
            });

            for (ObjectAnimator animator : animators) {
                animator.start();
            }
        });
    }

    private void handleRaceFinish() {
        raceInProgress = false;

        for (ObjectAnimator animator : animators) {
            animator.cancel();
        }

        ImageView[] animals = {binding.animal1, binding.animal2, binding.animal3};
        int winnerIndex = 0;
        float maxTranslation = 0;

        for (int i = 0; i < animals.length; i++) {
            if (animals[i].getTranslationX() > maxTranslation) {
                maxTranslation = animals[i].getTranslationX();
                winnerIndex = i;
            }
        }

        if (selectedAnimal == winnerIndex) {
            binding.resultText.setText("Bạn đoán đúng rồi!");
        } else {
            binding.resultText.setText("Bạn đoán sai rồi!");
        }

        updateScores(winnerIndex);
        updateScoreDisplay();

        binding.playButton.setEnabled(true);
    }

    private void updateScores(int winnerIndex) {
        for (int i = 0; i < scores.length; i++) {
            if (i == winnerIndex) {
                scores[i] += 10;
            } else {
                scores[i] -= 5;
            }
        }
    }

    private void resetAnimalPositions() {
        binding.animal1.setTranslationX(0);
        binding.animal2.setTranslationX(0);
        binding.animal3.setTranslationX(0);
    }

    private void updateScoreDisplay() {
        binding.score1.setText(String.valueOf(scores[0]));
        binding.score2.setText(String.valueOf(scores[1]));
        binding.score3.setText(String.valueOf(scores[2]));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        for (ObjectAnimator animator : animators) {
            if (animator.isRunning()) {
                animator.cancel();
            }
        }
        animators.clear();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        binding = null;
    }
}