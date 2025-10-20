drop table  calendar_events;
drop table  calendar_plan
-- 달력이벤트 추가테이블
-- ai를 사용하지 않는거
CREATE TABLE calendar_events (
                                 id SERIAL PRIMARY KEY,
                                 title VARCHAR(255) NOT NULL,
                                 start_date VARCHAR(50) NOT NULL,
                                 end_date VARCHAR(50)
);

-- 계획테이블
-- ai를 사용하기 위해 필요한 테이블
CREATE TABLE study_plan (
                            id SERIAL PRIMARY KEY,
                            title VARCHAR(255) NOT NULL,
                            start_date VARCHAR(50) NOT NULL,
                            end_date VARCHAR(50)
);

-- 상세시간표
-- ai를 사용하기 위해 필요한 테이블
CREATE TABLE time_block (
                            id SERIAL PRIMARY KEY,
                            study_plan_id INT NOT NULL,
                            time_range VARCHAR(255),
                            activity VARCHAR(255),
                            goal VARCHAR(255),
                            FOREIGN KEY (study_plan_id) REFERENCES study_plan(id) ON DELETE CASCADE
);

-- 순공타이머 테이블
CREATE TABLE STUDY_LOG (
                           id SERIAL PRIMARY KEY,
                           start_time TIMESTAMP NOT NULL,
                           end_time TIMESTAMP NOT NULL
);