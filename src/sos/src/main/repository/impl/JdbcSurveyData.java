package repository.impl;

import model.DateOption;
import model.Membership;
import model.Participation;
import model.Survey;
import model.User;
import repository.SurveyData;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class JdbcSurveyData implements SurveyData {
    private Connection connection;
    private final String connectionString;
    private final String userName;
    private final String password;

    public JdbcSurveyData(String connectionString, String userName, String password) {
        this.connectionString = connectionString;
        this.userName = userName;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(connectionString, userName, password);
        }
        return connection;
    }

    @Override
    public List<Survey> getAllSurveys(String username) throws Exception {
        String sql = "SELECT * FROM Survey s WHERE s.owner_username = ?" +
                " OR EXISTS(SELECT 1 FROM Membership m WHERE m.survey_id = s.survey_id AND m.username = ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, username);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Survey> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(loadSurvey(rs));
                }
                return list;
            }
        }
    }

    @Override
    public List<Survey> getOwnSurveys(String username) throws Exception {
        String sql = "SELECT * FROM Survey WHERE owner_username = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Survey> list = new ArrayList<>();
                while (rs.next()) list.add(loadSurvey(rs));
                return list;
            }
        }
    }

    @Override
    public List<Survey> getOpenSurveys(String username) throws Exception {
        String sql = "SELECT * FROM Survey WHERE status = 'OPEN' AND closing_date_time > NOW()";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            List<Survey> list = new ArrayList<>();
            while (rs.next()) list.add(loadSurvey(rs));
            return list;
        }
    }

    @Override
    public List<Survey> getFinishedSurveys(String username) throws Exception {
        String sql = "SELECT * FROM Survey WHERE status IN ('FINISHED','CLOSED_BY_CREATOR') OR closing_date_time < NOW()";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            List<Survey> list = new ArrayList<>();
            while (rs.next()) list.add(loadSurvey(rs));
            return list;
        }
    }

    @Override
    public List<Survey> getSurveysById(List<String> surveyIds) throws Exception {
        if (surveyIds.isEmpty()) return new ArrayList<>();
        String placeholders = surveyIds.stream().map(id -> "?").collect(Collectors.joining(","));
        String sql = "SELECT * FROM Survey WHERE survey_id IN (" + placeholders + ")";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            for (int i = 0; i < surveyIds.size(); i++) stmt.setString(i+1, surveyIds.get(i));
            try (ResultSet rs = stmt.executeQuery()) {
                List<Survey> list = new ArrayList<>();
                while (rs.next()) list.add(loadSurvey(rs));
                return list;
            }
        }
    }

    @Override
    public Survey getSurveyById(String surveyId) throws Exception {
        String sql = "SELECT * FROM Survey WHERE survey_id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, surveyId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return loadSurvey(rs);
                else throw new Exception("Survey not found");
            }
        }
    }

    @Override
    public void createSurvey(Survey survey) throws Exception {
        String sql = "INSERT INTO Survey (survey_id, owner_username, title, description, location, closing_date_time, status)" +
                " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, survey.getSurveyId());
            stmt.setString(2, survey.getOwnerUsername());
            stmt.setString(3, survey.getTitle());
            stmt.setString(4, survey.getDescription());
            stmt.setString(5, survey.getLocation());
            stmt.setTimestamp(6, Timestamp.valueOf(survey.getClosingDateTime()));
            stmt.setString(7, survey.getStatus().name());
            stmt.executeUpdate();
            // date options
            for (DateOption opt : survey.getDateOptions()) addDateOption(survey.getSurveyId(), opt);
            // participants
            for (Membership m : survey.getParticipants()) addParticipant(survey.getSurveyId(), new User(m.getUsername(), null, null, null, null));
            // votes
            for (Participation p : survey.getVotes()) setParticipation(survey.getSurveyId(), p);
        }
    }

    @Override
    public void updateSurvey(Survey survey) throws Exception {
        String surveyId = survey.getSurveyId();
        Connection conn = getConnection();
        // Transaktion starten
        conn.setAutoCommit(false);
        try {
            // Survey-Hauptdaten updaten
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Survey " +
                            "   SET title = ?, description = ?, location = ?, closing_date_time = ?, status = ? " +
                            " WHERE survey_id = ?")) {
                ps.setString(1, survey.getTitle());
                ps.setString(2, survey.getDescription());
                ps.setString(3, survey.getLocation());
                ps.setTimestamp(4, Timestamp.valueOf(survey.getClosingDateTime()));
                ps.setString(5, survey.getStatus().name());
                ps.setString(6, surveyId);
                ps.executeUpdate();
            }

            // Participations komplett löschen
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM Participation WHERE survey_id = ?")) {
                ps.setString(1, surveyId);
                ps.executeUpdate();
            }

            // Memberships komplett löschen
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM Membership WHERE survey_id = ?")) {
                ps.setString(1, surveyId);
                ps.executeUpdate();
            }

            // DateOptions komplett löschen
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM DateOption WHERE survey_id = ?")) {
                ps.setString(1, surveyId);
                ps.executeUpdate();
            }

            // DateOptions neu einfügen
            for (DateOption opt : survey.getDateOptions()) {
                addDateOption(surveyId, opt);
            }

            // Memberships neu einfügen
            for (Membership m : survey.getParticipants()) {
                addParticipant(surveyId,
                        new User(m.getUsername(), null, null, null, null));
            }

            // Participations (Votes) neu einfügen
            for (Participation p : survey.getVotes()) {
                setParticipation(surveyId, p);
            }

            // alles committen
            conn.commit();
        } catch (Exception e) {
            // bei jedem Fehler zurückrollen
            conn.rollback();
            throw e;
        } finally {
            // Transaktion beenden
            conn.setAutoCommit(true);
        }
    }

    @Override
    public void addDateOption(String surveyId, DateOption option) throws Exception {
        String sql = "INSERT INTO DateOption (survey_id, start_date, start_time, end_date, end_time) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, surveyId);
            stmt.setDate(2, Date.valueOf(option.getStartDate()));
            stmt.setTime(3, option.getStartTime()!=null?Time.valueOf(option.getStartTime()):null);
            stmt.setDate(4, option.getEndDate()!=null?Date.valueOf(option.getEndDate()):null);
            stmt.setTime(5, option.getEndTime()!=null?Time.valueOf(option.getEndTime()):null);
            stmt.executeUpdate();
        }
    }

    @Override
    public void removeDateOption(String surveyId, DateOption option) throws Exception {
        String sql = """
        DELETE FROM DateOption
         WHERE survey_id = ?
           AND start_date  = ?
           AND start_time <=> ?
           AND end_date   <=> ?
           AND end_time   <=> ?
        """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, surveyId);
            ps.setDate(2, Date.valueOf(option.getStartDate()));
            if (option.getStartTime() != null) {
                ps.setTime(3, Time.valueOf(option.getStartTime()));
            } else {
                ps.setNull(3, java.sql.Types.TIME);
            }
            if (option.getEndDate() != null) {
                ps.setDate(4, Date.valueOf(option.getEndDate()));
            } else {
                ps.setNull(4, java.sql.Types.DATE);
            }
            if (option.getEndTime() != null) {
                ps.setTime(5, Time.valueOf(option.getEndTime()));
            } else {
                ps.setNull(5, java.sql.Types.TIME);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void setParticipation(String surveyId, Participation p) throws Exception {
        // delete existing selections + preferred
        String del = "DELETE FROM Participation WHERE survey_id=? AND username=?";
        try (PreparedStatement d = getConnection().prepareStatement(del)) {
            d.setString(1, surveyId);
            d.setString(2, p.getUsername());
            d.executeUpdate();
        }
        // insert each selected
        String ins = "INSERT INTO Participation (survey_id, username, date_option_id, preferred, timestamp) VALUES (?,?,?,?,?)";
        for (DateOption opt : p.getSelectedOptions()) {
            try (PreparedStatement s = getConnection().prepareStatement(ins)) {
                s.setString(1, surveyId);
                s.setString(2, p.getUsername());
                // lookup option id
                int optId = findDateOptionId(surveyId, opt);
                s.setInt(3, optId);
                s.setBoolean(4, opt.equals(p.getPreferredOption()));
                s.setTimestamp(5, Timestamp.valueOf(p.getTimestamp()));
                s.executeUpdate();
            }
        }
    }

    @Override
    public void removeParticipation(String surveyId, Participation participation) throws Exception {
        String sql = "DELETE FROM Participation WHERE survey_id=? AND username=?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, surveyId);
            stmt.setString(2, participation.getUsername());
            stmt.executeUpdate();
        }
    }

    @Override
    public void addParticipant(String surveyId, User user) throws Exception {
        String sql = "INSERT INTO Membership (survey_id, username, invited_at, joined_at) VALUES (?,?,?,?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, surveyId);
            stmt.setString(2, user.getUsername());
            stmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(4, null);
            stmt.executeUpdate();
        }
    }

    @Override
    public void removeParticipant(String surveyId, User user) throws Exception {
        String sql = "DELETE FROM Membership WHERE survey_id=? AND username=?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, surveyId);
            stmt.setString(2, user.getUsername());
            stmt.executeUpdate();
        }
    }

    @Override
    public void updateSurveyStatus(String surveyId, Survey.SurveyStatus status) throws Exception {
        String sql = "UPDATE Survey SET status=? WHERE survey_id=?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setString(2, surveyId);
            stmt.executeUpdate();
        }
    }

    @Override
    public void deleteSurvey(String surveyId) throws Exception {
        // cascades: participation, membership, dateoption, survey
        try (Statement stmt = getConnection().createStatement()) {
            stmt.executeUpdate("DELETE FROM Participation WHERE survey_id='"+surveyId+"'");
            stmt.executeUpdate("DELETE FROM Membership WHERE survey_id='"+surveyId+"'");
            stmt.executeUpdate("DELETE FROM DateOption WHERE survey_id='"+surveyId+"'");
            stmt.executeUpdate("DELETE FROM Survey WHERE survey_id='"+surveyId+"'");
        }
    }

    @Override
    public void joinSurveyById(String surveyId, String username) throws Exception {
        String sql = "UPDATE Membership SET joined_at=?, joined_at=joined_at WHERE survey_id=? AND username=?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setString(2, surveyId);
            stmt.setString(3, username);
            stmt.executeUpdate();
        }
    }

    // ---- Helpers ----
    private Survey loadSurvey(ResultSet rs) throws SQLException {
        String id = rs.getString("survey_id");
        String owner = rs.getString("owner_username");
        String title = rs.getString("title");
        String desc = rs.getString("description");
        String loc = rs.getString("location");
        LocalDateTime closing = rs.getTimestamp("closing_date_time").toLocalDateTime();
        // lade zuerst alle teilnehmer und votes
        List<Membership>  participants  = loadParticipants(id);
        List<Participation> votes      = loadVotes(id);
        Survey.SurveyStatus status     = Survey.SurveyStatus.valueOf(rs.getString("status"));

        // baue das Survey-Objekt mit ALLEN Daten auf einmal
        return new Survey(
                id,
                owner,
                title,
                desc,
                loc,
                loadDateOptions(id),
                participants,
                votes,
                closing,
                status
        );
    }

    private List<Membership> loadParticipants(String surveyId) throws SQLException {
        String sql = "SELECT * FROM Membership WHERE survey_id=?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, surveyId);
            try (ResultSet rs = stmt.executeQuery()) {
                List<Membership> list = new ArrayList<>();
                while (rs.next()) {
                    Membership m = new Membership(rs.getString("username"));
                    Timestamp joined = rs.getTimestamp("joined_at");
                    if (joined != null) m.setJoined();
                    list.add(m);
                }
                return list;
            }
        }
    }
    private List<Participation> loadVotes(String surveyId) throws SQLException {
        String sql = "SELECT date_option_id, username, preferred, timestamp FROM Participation WHERE survey_id=?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, surveyId);
            try (ResultSet rs = stmt.executeQuery()) {
                // sammle pro User die ausgewählten option_ids, die Präferenz und den Zeitstempel
                Map<String, List<Integer>> selections = new HashMap<>();
                Map<String, Integer> prefMap         = new HashMap<>();
                Map<String, Timestamp> timesMap      = new HashMap<>();

                while (rs.next()) {
                    String user = rs.getString("username");
                    int optId   = rs.getInt("date_option_id");
                    selections.computeIfAbsent(user, k -> new ArrayList<>()).add(optId);
                    if (rs.getBoolean("preferred")) {
                        prefMap.put(user, optId);
                    }
                    timesMap.put(user, rs.getTimestamp("timestamp"));
                }

                List<Participation> votes = new ArrayList<>();
                for (String user : selections.keySet()) {
                    // 1) Baue die Liste der ausgewählten Optionen
                    List<DateOption> selected = selections.get(user).stream()
                            .map(optId -> {
                                try {
                                    return findDateOptionById(optId);
                                } catch (SQLException e) {
                                    throw new RuntimeException("Error loading DateOption id=" + optId, e);
                                }
                            })
                            .collect(Collectors.toList());

                    // 2) Ermittle die bevorzugte Option (falls vorhanden)
                    DateOption preferred = null;
                    if (prefMap.containsKey(user)) {
                        int prefId = prefMap.get(user);
                        try {
                            preferred = findDateOptionById(prefId);
                        } catch (SQLException e) {
                            throw new RuntimeException("Error loading preferred DateOption id=" + prefId, e);
                        }
                    }

                    // 3) Zeitstempel
                    LocalDateTime ts = timesMap.get(user).toLocalDateTime();

                    votes.add(new Participation(user, selected, preferred, ts));
                }
                return votes;
            }
        }
    }



    private List<DateOption> loadDateOptions(String surveyId) throws SQLException {
        String sql = """
            SELECT id, start_date, start_time, end_date, end_time
              FROM DateOption
             WHERE survey_id = ?
             ORDER BY id
            """;
        List<DateOption> opts = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, surveyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    LocalDate startDate = rs.getDate("start_date").toLocalDate();
                    Time startTime = rs.getTime("start_time");
                    Date endDateSql = rs.getDate("end_date");
                    Time endTime = rs.getTime("end_time");

                    DateOption opt;
                    if (startTime == null) {
                        // nur Datum
                        opt = new DateOption(startDate);
                    } else if (endDateSql == null && endTime == null) {
                        // Datum + Startzeit
                        opt = new DateOption(startDate, startTime.toLocalTime());
                    } else {
                        // voll ausgefüllte Option
                        LocalDate endDate = endDateSql.toLocalDate();
                        opt = new DateOption(startDate,
                                startTime.toLocalTime(),
                                endDate,
                                endTime != null
                                        ? endTime.toLocalTime()
                                        : null);
                    }
                    opts.add(opt);
                }
            }
        }
        return opts;
    }

    /**
     * Findet eine einzelne DateOption nach ihrer ID.
     */
    public DateOption findDateOptionById(int id) throws SQLException {
        String sql = """
            SELECT start_date, start_time, end_date, end_time
              FROM DateOption
             WHERE id = ?
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                LocalDate startDate = rs.getDate("start_date").toLocalDate();
                Time startTime = rs.getTime("start_time");
                Date endDateSql = rs.getDate("end_date");
                Time endTime = rs.getTime("end_time");

                if (startTime == null) {
                    return new DateOption(startDate);
                } else if (endDateSql == null && endTime == null) {
                    return new DateOption(startDate, startTime.toLocalTime());
                } else {
                    LocalDate endDate = endDateSql.toLocalDate();
                    return new DateOption(startDate,
                            startTime.toLocalTime(),
                            endDate,
                            endTime != null
                                    ? endTime.toLocalTime()
                                    : null);
                }
            }
        }
    }


    /**
     * Findet die ID einer DateOption anhand ihrer Felder.
     */
    private int findDateOptionId(String surveyId, DateOption opt) throws SQLException {
        String sql = """
        SELECT id
          FROM DateOption
         WHERE survey_id = ?
           AND start_date = ?
           AND start_time <=> ?
           AND end_date   <=> ?
           AND end_time   <=> ?
        """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, surveyId);
            ps.setDate(2, Date.valueOf(opt.getStartDate()));
            ps.setTime(3, opt.getStartTime() != null ? Time.valueOf(opt.getStartTime()) : null);
            ps.setDate(4, opt.getEndDate()   != null ? Date.valueOf(opt.getEndDate())   : null);
            ps.setTime(5, opt.getEndTime()   != null ? Time.valueOf(opt.getEndTime())   : null);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                } else {
                    throw new SQLException("Kein DateOption-Eintrag gefunden für: " + opt);
                }
            }
        }
    }
}