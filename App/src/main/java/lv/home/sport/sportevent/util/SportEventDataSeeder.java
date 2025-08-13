package lv.home.sport.sportevent.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.stream.IntStream;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import lv.home.sport.sportevent.model.entity.SportEvent;
import lv.home.sport.sportevent.model.enums.SportEventStatus;
import lv.home.sport.sportevent.repository.SportEventRepository;
import net.datafaker.Faker;
import net.datafaker.providers.base.Options;

@Component
public class SportEventDataSeeder implements CommandLineRunner {

    private SportEventRepository repository;
    private final Faker faker = new Faker();
    private Options opt;

    public SportEventDataSeeder(SportEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            return;
        }

        // in past
        IntStream.range(0, 5).forEach(temp -> {
            genereteSportEvent(getPastDate());
        });
        genereteSportEvent(getPastDate(), SportEventStatus.ACTIVE);
        genereteSportEvent(getPastDate(), SportEventStatus.INACTIVE);
        genereteSportEvent(getPastDate(), SportEventStatus.FINISHED);

        // in future
        IntStream.range(0, 5).forEach(temp -> {
            genereteSportEvent(getFutureDate());
        });

        genereteSportEvent(getFutureDate(), SportEventStatus.ACTIVE);
        genereteSportEvent(getFutureDate(), SportEventStatus.INACTIVE);
        genereteSportEvent(getFutureDate(), SportEventStatus.FINISHED);
    }

    private void genereteSportEvent(LocalDateTime startTime) {
        // get random status
        SportEventStatus status = getOptions().option(SportEventStatus.class);
        genereteSportEvent(startTime, status);
    }

    private void genereteSportEvent(LocalDateTime startTime, SportEventStatus status) {
        SportEvent event = new SportEvent();
        event.setName(faker.address().city() + " " + startTime.toString());
        event.setSport(faker.olympicSport().summerOlympics());

        event.setStatus(status);
        event.setStartTime(startTime);
        repository.save(event);
    }

    private Options getOptions() {
        if (this.opt == null) {
            this.opt = faker.options();
        }

        return this.opt;
    }

    private LocalDateTime getPastDate() {
        return convertToLocalDateTime(faker.timeAndDate().past());
    }

    private LocalDateTime getFutureDate() {
        return convertToLocalDateTime(faker.timeAndDate().future());
    }

    private LocalDateTime convertToLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
