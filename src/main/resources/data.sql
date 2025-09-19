INSERT IGNORE INTO roles (id,name) VALUES (1,'USER');
INSERT IGNORE INTO roles (id,name) VALUES (2,'ADMIN');

INSERT IGNORE INTO users (id,first_name,email,password) VALUES (100,'admin','devansh@admin.com','$2a$10$G4IR5yjbxokJRp7taj2wFuogC57u.G9vNK2ZjIv5SNTYTRW2i3oAe');
INSERT IGNORE INTO user_roles (user_id,role_id) VALUES (100,2);