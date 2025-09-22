package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Survey implements Serializable {


    public boolean isSurveyOwner(String username) {
        return ownerUsername != null && ownerUsername.equals(username);
    }

    public enum SurveyStatus {
        OPEN,
        CLOSED_BY_CREATOR,
        FINISHED
    }

    private static final long serialVersionUID = 6407851567741305538L;
    private final String surveyId;
    private final String ownerUsername; // Optional: if you want to track who created the survey
    private String title;
    private String description;
    private String location;
    private List<DateOption> dateOptions;
    private List<Membership> participants; // Optional: if you want to track usernames
    private List<Participation> votes;
    private LocalDateTime closingDateTime;
    private final DateOption preferredOption;
    private SurveyStatus status; // Default status is OPEN
    private SurveyStatus previousStatus; // Optional: if you want to track previous status

    public Survey(String surveyId, String ownerUsername, String title, String description, String location,
                  List<DateOption> dateOptions,
                  List<Membership> participants, List<Participation> votes,
                  LocalDateTime closingDateTime, SurveyStatus status) {
        this.surveyId = surveyId;
        this.ownerUsername = ownerUsername; // Owner can be set later if needed
        this.title = title;
        this.description = description;
        this.location = location;
        this.dateOptions = dateOptions; // Optionfal: if you want to track date options
        this.participants = participants;
        this.votes = votes;
        this.closingDateTime = closingDateTime;
        this.preferredOption = calculatedPreferredDateOption();
        this.status = status != null ? status : SurveyStatus.OPEN; // Default to OPEN if not provided
        this.previousStatus = null; // Optional: if you want to track previous status
    }



    public Survey(String surveyId, String ownerUsername, String title, String description, String location,
                  List<DateOption> dateOptions,
                  List<String> participantsUsernames,
                  LocalDateTime closingDateTime) {
        this.surveyId = surveyId;
        this.ownerUsername = ownerUsername; // Owner can be set later if needed
        this.title = title;
        this.description = description;
        this.location = location;
        this.dateOptions = dateOptions; // Optional: if you want to track date options
        this.participants = participantsUsernames.stream()
                .map(Membership::new) // Convert usernames to Membership objects
                .collect(Collectors.toList());
        this.votes = new ArrayList<>();
        this.closingDateTime = closingDateTime;
        this.preferredOption = calculatedPreferredDateOption();
        this.status = status != null ? status : (closingDateTime.isAfter(LocalDateTime.now()) ? SurveyStatus.OPEN : SurveyStatus.FINISHED); // Default to OPEN if not provided
    }

    public Survey() {
        this.surveyId = null;
        this.ownerUsername = null;
        this.title = null;
        this.description = null;
        this.location = null;
        this.dateOptions = null; // Optional: if you want to track date options
        this.participants = null;
        this.votes = null;
        this.closingDateTime = null;
        this.preferredOption = calculatedPreferredDateOption();
        this.status = SurveyStatus.OPEN; // Default to OPEN if not provided
    }

    public String getSurveyId() {
        return surveyId;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }
        this.description = description;
    }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location cannot be null or empty");
        }
        this.location = location;
    }
    public List<Membership> getParticipants() {
        return participants;
    }
    public void setParticipants(List<Membership> participants) {
        this.participants.clear();
        if (participants != null) {
            this.participants = participants;
        }
    }

    public List<Participation> getVotes() {
        return votes;
    }
    public List<Participation> getVotesForOption(DateOption option) {
        if (option == null || votes == null) {
            return List.of();
        }
        return votes.stream()
                .filter(v -> v.getSelectedOptions().contains(option))
                .collect(Collectors.toList());
    }

    public void setVotes(List<Participation> votes) {
        if (votes == null) {
            throw new IllegalArgumentException("Votes cannot be null");
        }
        this.votes = votes;
    }
    public List<DateOption> getDateOptions() {
        return dateOptions;
    }
    public void setDateOptions(List<DateOption> dateOptions) {
        if (dateOptions == null || dateOptions.isEmpty()) {
            throw new IllegalArgumentException("Date options cannot be null or empty");
        }
        this.dateOptions = dateOptions;
    }
    public LocalDateTime getClosingDateTime() {
        return closingDateTime;
    }
    public void setClosingDateTime(LocalDateTime closingDateTime) {
        if (closingDateTime == null || closingDateTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Closing date and time cannot be null or in the past");
        }
        this.closingDateTime = closingDateTime;
    }
    public DateOption getPreferredDateOption() {
        return calculatedPreferredDateOption();
    }

    public String getParticipationRate() {
        int total = participants.size();
        int actual = votes.size();
        double percentage = total == 0 ? 0 : (actual * 100.0 / total);
        return actual + "/" + total + " (" + String.format("%.1f", percentage) + "%)";
    }

    public String getPreferredDateFormatted() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm 'Uhr'");
        return preferredOption != null ?  preferredOption.toString() : null;
    }

    public SurveyStatus getStatus() {
        return status;
    }
    public void setStatus(SurveyStatus status) {
        previousStatus = this.status; // Optional: if you want to track previous status
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }
    public SurveyStatus getPreviousStatus() {
        return previousStatus;
    }
    @Override
    public String toString() {
        return "Survey{" +
                "title='" + title + '\'' +
                ", endDate=" + closingDateTime +
                ", preferredDateTime=" + (calculatedPreferredDateOption() != null ? calculatedPreferredDateOption().toString() : "-") +
                ", options=" + (dateOptions != null ? dateOptions.stream().map(DateOption::toString).collect(Collectors.joining(", ")) : "none") +
                '}';
    }


    private DateOption calculatedPreferredDateOption() {
        if (votes == null || votes.isEmpty() || dateOptions == null || dateOptions.isEmpty()) {
            return null;
        }

        Map<DateOption, Integer> selectionCount = new HashMap<>();
        Map<DateOption, Integer> preferredCount = new HashMap<>();

        // Zählen wie oft jede Option gewählt und bevorzugt wurde
        for (Participation vote : votes) {
            for (DateOption option : vote.getSelectedOptions()) {
                selectionCount.put(option, selectionCount.getOrDefault(option, 0) + 1);
            }
            DateOption preferred = vote.getPreferredOption();
            if (preferred != null) {
                preferredCount.put(preferred, preferredCount.getOrDefault(preferred, 0) + 1);
            }
        }

        // Beste Option anhand der Regeln finden
        DateOption bestOption = null;
        int bestSelected = -1;
        int bestPreferred = -1;

        for (DateOption option : dateOptions) {
            int selected = selectionCount.getOrDefault(option, 0);
            int preferred = preferredCount.getOrDefault(option, 0);

            if (selected > bestSelected || (selected == bestSelected && preferred > bestPreferred)) {
                bestOption = option;
                bestSelected = selected;
                bestPreferred = preferred;
            }
        }

        return bestOption;
    }


    public Double getRelativeVotes(DateOption opt) {
        long totalVotes = votes.size();

        long votesForOption = votes.stream()
                .filter(v -> v.getSelectedOptions().contains(opt))
                .count();
        double percentage = (totalVotes == 0 ? 0.0 : (double) votesForOption * 100.0 / totalVotes);
        return Math.round(percentage * 100.0) / 100.0; // auf 2 Nachkommastellen runden
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Survey)) return false;
        Survey survey = (Survey) o;
        return surveyId.equals(survey.surveyId);
    }
    @Override
    public int hashCode() {
        return surveyId != null ? surveyId.hashCode() : 0;
    }
}