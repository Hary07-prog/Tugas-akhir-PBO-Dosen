package academic.viewmodel;

import academic.dao.PeriodDAO;
import academic.model.AcademicPeriod;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PeriodViewModel {
    private final PeriodDAO periodDAO;

    private List<AcademicPeriod> periods = new ArrayList<>();

    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    public PeriodViewModel(PeriodDAO periodDAO) {
        this.periodDAO = periodDAO;
    }

    public List<AcademicPeriod> getPeriods() {
        return new ArrayList<>(periods);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public void loadPeriods() throws SQLException {
        periods = periodDAO.findAll();

        changes.firePropertyChange(
            "periods", null, getPeriods()
        );
    }

    public void addPeriod(String periodName) throws SQLException {
        validate(periodName);

        periodDAO.insert(
            new AcademicPeriod(0, periodName.trim(), false)
        );

        loadPeriods();
    }

    public void updatePeriod(
            int periodId,
            String periodName) throws SQLException {
        validate(periodName);

        int rows = periodDAO.update(
            new AcademicPeriod(periodId, periodName.trim(), false)
        );

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Periode tidak ditemukan."
            );
        }

        loadPeriods();
    }

    public void deletePeriod(int periodId) throws SQLException {
        for (AcademicPeriod p : periods) {
            if (p.getPeriodId() == periodId && p.isActive()) {
                throw new IllegalArgumentException(
                    "Periode yang sedang aktif tidak boleh dihapus."
                );
            }
        }

        int rows = periodDAO.delete(periodId);

        if (rows == 0) {
            throw new IllegalArgumentException(
                "Periode tidak ditemukan."
            );
        }

        loadPeriods();
    }

    public void activatePeriod(int periodId) throws SQLException {
        periodDAO.setActive(periodId);

        loadPeriods();
    }

    private void validate(String periodName) {
        if (periodName == null || periodName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Nama Periode wajib diisi (contoh: 2026/2027 Ganjil)."
            );
        }

        if (periodName.trim().length() > 50) {
            throw new IllegalArgumentException(
                "Nama Periode maksimal 50 karakter."
            );
        }
    }
}
