drop table  calendar_events;
drop table  calendar_plan

CREATE TABLE calendar_events (
                                 id SERIAL PRIMARY KEY,
                                 title VARCHAR(255) NOT NULL,
                                 start_date VARCHAR(50) NOT NULL,
                                 end_date VARCHAR(50)
);

CREATE TABLE study_plan (
                            id SERIAL PRIMARY KEY,
                            title VARCHAR(255) NOT NULL,
                            start_date VARCHAR(50) NOT NULL,
                            end_date VARCHAR(50)
);