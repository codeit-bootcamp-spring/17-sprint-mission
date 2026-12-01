package com.sprint.mission.discodeit.service.file;
/*
create(): 비즈니스로직 - User user = new User(username, email, password) -> 새로운 사용자 생성

          저장 - Map<UUID, User> data = load() -> 파일에서 기존 사용자 데이터 Map으로 읽어오기
                data.put(user.getId(), user) -> 새로운 사용자 정보 Map에 정보 추가
                save(data) -> 파일에 변경된 Map을 덮어쓰기
find(): 비즈니스로직 - if (user == null) {
                throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);} -> 없으면 예외

        저장 - User user = load().get(userId) -> 파일에서 기존 사용자 데이터 읽어오기

findAll(): 저장 - return new ArrayList<>(load().values()) -> 파일에서 전체 사용자 데이터를 읽어 List로 반환

update(): 비즈니스로직 - if (user == null) {
                        throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);} -> 없으면 예외처리
                        user.update(username, email, password);  ->  새로운 정보로 바꾸기
          저장 - Map<UUID, User> data = load(); -> 파일에서 기존 사용자 Map으로 읽어오기
                User user = data.get(userId); -> 읽어온 Map에서 사용자 정보 읽어오기
                save(data); -> 파일에 변경된 Map을 덮어쓰기
delete(): 비즈니스로직 -  if (data.remove(userId) == null) {
                throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
            } -> 없으면 예외처리
          저장 - Map<UUID, User> data = load() -> 파일에서 기존 사용자 Map으로읽어오기
                data.remove(userId) -> 읽어온 Map에서 사용자 정보 제거
                save(data); -> 파일에 변경된 Map을 덮어쓰기


    */
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
public class FileUserService implements UserService {
    private final Path filePath = Path.of("file-data", "users.ser");
    @SuppressWarnings("unchecked")
    private Map<UUID,User> load(){
        if(!Files.exists(filePath)){ //파일이 없으면 빈 맵 생성
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            return(Map<UUID, User>) in.readObject(); // 파일에서 바이트로 읽어오고 객체로 변환 Map<UUID, User>) 형태인걸 알려주기 위해 작성
        } catch (IOException | ClassNotFoundException e){ // 못읽어오거나 변환할때 클래스를 못찾는다면 에러
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e); //에러문구 출력, 에러저장
        }
    }
    private void save(Map<UUID,User>data){
        try {
            Files.createDirectories(filePath.getParent());   // file-data 폴더가 없으면 만듭니다.
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data); //객체를 바이트로 변환하고 실제 파일에 기록
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }


        @Override
        public User create(String username, String email, String password) {
            Map<UUID, User> data = load();
            User user = new User(username, email, password);
            data.put(user.getId(), user);
            save(data);
            return user;
        }

        @Override
        public User find(UUID userId) {
            User user = load().get(userId);
            if (user == null) {
                throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
            }
            return user;
        }

        @Override
        public List<User> findAll() {
            return new ArrayList<>(load().values());
        }

        @Override
        public User update(UUID userId, String username, String email, String password) {
            Map<UUID, User> data = load();
            User user = data.get(userId);
            if (user == null) {
                throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
            }
            user.update(username, email, password);
            save(data);   // 바꾼 객체를 다시 저장해야 파일에 반영됩니다.
            return user;
        }

        @Override
        public void delete(UUID userId) {
            Map<UUID, User> data = load();
            if (data.remove(userId) == null) {
                throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
            }
            save(data);
        }
    }





