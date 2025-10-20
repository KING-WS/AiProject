-- 메뉴 테이블
CREATE TABLE IF NOT EXISTS menu (
    menu_id SERIAL PRIMARY KEY,
    menu_name VARCHAR(100) NOT NULL,
    price INTEGER NOT NULL,
    image_name VARCHAR(255),
    category VARCHAR(50),
    description TEXT,
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 토핑 테이블
CREATE TABLE IF NOT EXISTS topping (
    topping_id SERIAL PRIMARY KEY,
    topping_name VARCHAR(100) NOT NULL,
    price INTEGER NOT NULL,
    description TEXT,
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 사이드 메뉴 테이블
CREATE TABLE IF NOT EXISTS side_dish (
    side_dish_id SERIAL PRIMARY KEY,
    side_dish_name VARCHAR(100) NOT NULL,
    price INTEGER NOT NULL,
    description TEXT,
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- updated_at 자동 업데이트를 위한 트리거 함수
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 트리거 생성
DROP TRIGGER IF EXISTS update_menu_updated_at ON menu;
CREATE TRIGGER update_menu_updated_at
    BEFORE UPDATE ON menu
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_topping_updated_at ON topping;
CREATE TRIGGER update_topping_updated_at
    BEFORE UPDATE ON topping
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_side_dish_updated_at ON side_dish;
CREATE TRIGGER update_side_dish_updated_at
    BEFORE UPDATE ON side_dish
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 기본 데이터 삽입
INSERT INTO menu (menu_name, price, image_name, category, description) VALUES
('돈코츠라멘', 9000, 'donkotsu.jpg', '라멘', '진한 돼지뼈 육수에 면을 넣은 클래식 라멘'),
('미소라멘', 9500, 'miso.jpg', '라멘', '미소 페이스트를 넣어 깊은 맛을 낸 라멘'),
('소유라멘', 8500, 'shoyu.jpg', '라멘', '간장 기반의 깔끔한 맛의 라멘'),
('시오라멘', 8500, 'shio.jpg', '라멘', '소금 기반의 담백한 맛의 라멘');

INSERT INTO topping (topping_name, price, description) VALUES
('차슈', 1000, '구운 돼지고기 슬라이스'),
('계란', 500, '반숙 계란');

INSERT INTO side_dish (side_dish_name, price, description) VALUES
('교자', 3000, '만두');





