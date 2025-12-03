package com.project.travelplanner;

import java.util.List;

public class ItineraryService {

    private ItineraryDAO dao = new ItineraryDAO();

    public boolean addItinerary(Itinerary i) {
        return dao.create(i);
    }

    public List<Itinerary> getAll() {
        return dao.findAll();
    }

    public boolean update(Itinerary i) {
        return dao.update(i);
    }

    public boolean delete(int id) {
        return dao.delete(id);
    }
}
