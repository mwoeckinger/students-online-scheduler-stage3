package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import model.Survey;
import util.Session;

import java.time.format.DateTimeFormatter;
import java.util.Formatter;
import java.util.function.Consumer;

public class SurveyItemController {

    @FXML private Label titleLabel;
    @FXML private Label participationLabel;
    @FXML private Label endDateLabel;
    @FXML private Label preferredDateLabel;
    @FXML private HBox surveyItemContainer;
    @FXML private HBox infoBox;
    @FXML private Button editButton;
    private Survey survey;
    private Consumer<String> onClick;

    public void setData(Survey survey, Consumer<String> onClick) {
        this.survey = survey;
        this.onClick = onClick;
    }

    @FXML
    private void initialize() {
        surveyItemContainer.widthProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.doubleValue() < 530) {
                infoBox.setVisible(false);
                infoBox.setManaged(false);
            } else {
                infoBox.setVisible(true);
                infoBox.setManaged(true);
            }
        });
    }
    @FXML
    private void handleClick() {
        System.out.println("Survey clicked: " + survey.getTitle());
        if (onClick != null) onClick.accept(survey.getSurveyId());
    }
    private Consumer<String> onEdit; // Neuer Callback

    public void setData(Survey survey, Consumer<String> onClick, Consumer<String> onEdit) {
        this.survey = survey;
        this.onClick = onClick;
        this.onEdit = onEdit;

        participationLabel.setText(survey.getParticipationRate());
        endDateLabel.setText(
                survey.getClosingDateTime().format(
                        DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                ));
        preferredDateLabel.setText(survey.getPreferredDateOption() != null
                ? survey.getPreferredDateOption().toString()
                : "Keine Präferenz");

        boolean isOwnSurvey = Session.getCurrentUser().getUsername().equals(survey.getOwnerUsername());
        editButton.setVisible(isOwnSurvey);
        editButton.setManaged(isOwnSurvey);
        boolean hasVoted = survey.getVotes().stream()
                .anyMatch(vote -> vote.getUsername().equals(Session.getCurrentUser().getUsername()));
        titleLabel.setText((hasVoted ? "✅" : "🟠") + survey.getTitle());
    }

    @FXML
    private void handleEdit() {
        if (onEdit != null && survey != null) {
            onEdit.accept(survey.getSurveyId());
        }
    }
}