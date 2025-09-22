package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public class Participation implements Serializable {

    private static final long serialVersionUID = 5206311472673991411L; // for serialization compatibility
    private final String username;
    private List<DateOption> selectedOptions;
    private DateOption preferredOption;
    private LocalDateTime timestamp;

    public Participation(String user, List<DateOption> selectedOptions,
                         DateOption preferredOption, LocalDateTime timestamp) {
        this.username = user;
        this.selectedOptions = selectedOptions;
        this.preferredOption = preferredOption;
        this.timestamp = timestamp;
    }

    public String getUsername() {
        return username;
    }

    public List<DateOption> getSelectedOptions() {
        return selectedOptions;
    }

    public void setSelectedOptions(List<DateOption> selectedOptions) {
        this.timestamp = LocalDateTime.now();
        this.selectedOptions = selectedOptions;
    }

    public DateOption getPreferredOption() {
        return preferredOption;
    }

    public void setPreferredOption(DateOption preferredOption) {
        this.timestamp = LocalDateTime.now();
        this.preferredOption = preferredOption;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public boolean hasSelected(DateOption option) {
        return selectedOptions != null && selectedOptions.contains(option);
    }

    public boolean prefers(DateOption option) {
        return preferredOption != null && preferredOption.equals(option);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Participation)) return false;
        Participation that = (Participation) o;
        return username.equals(that.username);
    }
    @Override
    public int hashCode() {
        return username.hashCode();
    }
}