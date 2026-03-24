-- PostgreSQL dump for hotpot_auth schema
-- Database: hotpot
-- Schema: hotpot_auth

-- Create schema if not exists
CREATE SCHEMA IF NOT EXISTS hotpot_auth;

-- Set search path to use hotpot_auth schema
SET search_path TO hotpot_auth;

-- Drop tables if they exist
DROP TABLE IF EXISTS hotpot_auth.sys_user_role;
DROP TABLE IF EXISTS hotpot_auth.sys_user_profile;
DROP TABLE IF EXISTS hotpot_auth.sys_user_login_log;
DROP TABLE IF EXISTS hotpot_auth.sys_user;
DROP TABLE IF EXISTS hotpot_auth.sys_token_blacklist;
DROP TABLE IF EXISTS hotpot_auth.sys_sms_code;
DROP TABLE IF EXISTS hotpot_auth.sys_role_permission;
DROP TABLE IF EXISTS hotpot_auth.sys_role;
DROP TABLE IF EXISTS hotpot_auth.sys_resource_version;
DROP TABLE IF EXISTS hotpot_auth.sys_resource_permission;
DROP TABLE IF EXISTS hotpot_auth.sys_resource_group;
DROP TABLE IF EXISTS hotpot_auth.sys_resource_access_log;
DROP TABLE IF EXISTS hotpot_auth.sys_resource;
DROP TABLE IF EXISTS hotpot_auth.sys_permission;
DROP TABLE IF EXISTS hotpot_auth.sys_oauth2_user;
DROP TABLE IF EXISTS hotpot_auth.sys_dict_item;
DROP TABLE IF EXISTS hotpot_auth.sys_dict;

-- Create table: sys_dict
CREATE TABLE hotpot_auth.sys_dict (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  dict_name VARCHAR(50) NOT NULL,
  dict_code VARCHAR(50) NOT NULL,
  description VARCHAR(500) DEFAULT NULL,
  status SMALLINT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_dict.id IS '字典ID';
COMMENT ON COLUMN hotpot_auth.sys_dict.dict_name IS '字典名称';
COMMENT ON COLUMN hotpot_auth.sys_dict.dict_code IS '字典编码';
COMMENT ON COLUMN hotpot_auth.sys_dict.description IS '描述';
COMMENT ON COLUMN hotpot_auth.sys_dict.status IS '状态：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_dict.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_dict.update_time IS '更新时间';

ALTER TABLE hotpot_auth.sys_dict ADD CONSTRAINT uk_dict_code UNIQUE (dict_code);

-- Insert data: sys_dict
INSERT INTO hotpot_auth.sys_dict (dict_name, dict_code, description, status, create_time, update_time)
VALUES 
('用户性别', 'user_gender', '用户性别字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('用户状态', 'user_status', '用户状态字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('角色类型', 'role_type', '角色类型字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('权限类型', 'permission_type', '权限类型字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('资源类型', 'resource_type', '资源类型字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('数据权限范围', 'data_scope', '数据权限范围字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('登录类型', 'login_type', '登录类型字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('OAuth2提供商', 'oauth2_provider', 'OAuth2提供商字典', 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16');

-- Create table: sys_dict_item
CREATE TABLE hotpot_auth.sys_dict_item (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  dict_id BIGINT NOT NULL,
  item_label VARCHAR(50) NOT NULL,
  item_value VARCHAR(100) NOT NULL,
  item_sort INTEGER DEFAULT 0,
  status SMALLINT DEFAULT 1,
  description VARCHAR(200) DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_dict_item.id IS '字典项ID';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.dict_id IS '字典ID';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.item_label IS '字典项标签';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.item_value IS '字典项值';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.item_sort IS '排序';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.status IS '状态：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.description IS '描述';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_dict_item.update_time IS '更新时间';

CREATE INDEX idx_dict_id ON hotpot_auth.sys_dict_item (dict_id);
CREATE INDEX idx_item_sort ON hotpot_auth.sys_dict_item (item_sort);

-- Insert data: sys_dict_item
INSERT INTO hotpot_auth.sys_dict_item (dict_id, item_label, item_value, item_sort, status, description, create_time, update_time)
VALUES 
(1, '未知', '0', 1, 1, '未知性别', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(1, '男', '1', 2, 1, '男性', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(1, '女', '2', 3, 1, '女性', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(2, '禁用', '0', 1, 1, '禁用状态', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(2, '启用', '1', 2, 1, '启用状态', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(3, '系统角色', '1', 1, 1, '系统角色', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(3, '业务角色', '2', 2, 1, '业务角色', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(4, '菜单', '1', 1, 1, '菜单权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(4, '按钮', '2', 2, 1, '按钮权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(4, '接口', '3', 3, 1, '接口权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(4, '数据', '4', 4, 1, '数据权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(5, 'API接口', '1', 1, 1, 'API接口资源', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(5, '页面路由', '2', 2, 1, '页面路由资源', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(5, '按钮', '3', 3, 1, '按钮资源', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(5, '数据字段', '4', 4, 1, '数据字段资源', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(6, '全部数据', '1', 1, 1, '全部数据权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(6, '自定义数据', '2', 2, 1, '自定义数据权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(6, '本部门数据', '3', 3, 1, '本部门数据权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(6, '本部门及以下数据', '4', 4, 1, '本部门及以下数据权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(6, '仅本人数据', '5', 5, 1, '仅本人数据权限', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(7, '密码登录', 'password', 1, 1, '密码登录', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(7, '短信登录', 'sms', 2, 1, '短信登录', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(7, 'OAuth2登录', 'oauth2', 3, 1, 'OAuth2登录', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(8, '微信', 'wechat', 1, 1, '微信OAuth2', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(8, 'GitHub', 'github', 2, 1, 'GitHub OAuth2', '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
(8, 'Google', 'google', 3, 1, 'Google OAuth2', '2026-03-07 11:52:16', '2026-03-07 11:52:16');

-- Create table: sys_oauth2_user
CREATE TABLE hotpot_auth.sys_oauth2_user (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id BIGINT DEFAULT NULL,
  provider VARCHAR(20) NOT NULL,
  provider_user_id VARCHAR(100) NOT NULL,
  access_token VARCHAR(500) DEFAULT NULL,
  refresh_token VARCHAR(500) DEFAULT NULL,
  expires_in INTEGER DEFAULT NULL,
  token_type VARCHAR(20) DEFAULT NULL,
  scope VARCHAR(200) DEFAULT NULL,
  raw_user_info TEXT,
  union_id VARCHAR(100) DEFAULT NULL,
  nickname VARCHAR(50) DEFAULT NULL,
  avatar VARCHAR(255) DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.user_id IS '用户ID';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.provider IS 'OAuth2提供商：wechat,github,google等';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.provider_user_id IS '第三方用户ID';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.access_token IS '访问令牌';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.refresh_token IS '刷新令牌';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.expires_in IS '过期时间（秒）';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.token_type IS '令牌类型';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.scope IS '授权范围';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.raw_user_info IS '原始用户信息（JSON格式）';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.union_id IS '联合ID（微信）';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.nickname IS '昵称';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.avatar IS '头像';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_oauth2_user.update_time IS '更新时间';

ALTER TABLE hotpot_auth.sys_oauth2_user ADD CONSTRAINT uk_provider_user_id UNIQUE (provider, provider_user_id);
CREATE INDEX idx_user_id ON hotpot_auth.sys_oauth2_user (user_id);
CREATE INDEX idx_provider ON hotpot_auth.sys_oauth2_user (provider);

-- Create table: sys_permission
CREATE TABLE hotpot_auth.sys_permission (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  parent_id BIGINT DEFAULT 0,
  permission_name VARCHAR(50) NOT NULL,
  permission_code VARCHAR(100) NOT NULL,
  permission_type SMALLINT NOT NULL,
  path VARCHAR(200) DEFAULT NULL,
  component VARCHAR(200) DEFAULT NULL,
  icon VARCHAR(100) DEFAULT NULL,
  redirect VARCHAR(200) DEFAULT NULL,
  is_hidden SMALLINT DEFAULT 0,
  is_cache SMALLINT DEFAULT 1,
  is_affix SMALLINT DEFAULT 0,
  is_external SMALLINT DEFAULT 0,
  sort INTEGER DEFAULT 0,
  status SMALLINT DEFAULT 1,
  is_system SMALLINT DEFAULT 0,
  description VARCHAR(500) DEFAULT NULL,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT NULL,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT DEFAULT 0
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_permission.id IS '权限ID';
COMMENT ON COLUMN hotpot_auth.sys_permission.parent_id IS '父级权限ID';
COMMENT ON COLUMN hotpot_auth.sys_permission.permission_name IS '权限名称';
COMMENT ON COLUMN hotpot_auth.sys_permission.permission_code IS '权限编码';
COMMENT ON COLUMN hotpot_auth.sys_permission.permission_type IS '权限类型：1-菜单，2-按钮，3-接口，4-数据';
COMMENT ON COLUMN hotpot_auth.sys_permission.path IS '路由路径/接口路径';
COMMENT ON COLUMN hotpot_auth.sys_permission.component IS '组件路径';
COMMENT ON COLUMN hotpot_auth.sys_permission.icon IS '图标';
COMMENT ON COLUMN hotpot_auth.sys_permission.redirect IS '重定向路径';
COMMENT ON COLUMN hotpot_auth.sys_permission.is_hidden IS '是否隐藏：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_permission.is_cache IS '是否缓存：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_permission.is_affix IS '是否固定标签：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_permission.is_external IS '是否外链：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_permission.sort IS '排序';
COMMENT ON COLUMN hotpot_auth.sys_permission.status IS '状态：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_permission.is_system IS '是否系统权限：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_permission.description IS '描述';
COMMENT ON COLUMN hotpot_auth.sys_permission.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_permission.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_permission.update_by IS '更新人ID';
COMMENT ON COLUMN hotpot_auth.sys_permission.update_time IS '更新时间';
COMMENT ON COLUMN hotpot_auth.sys_permission.deleted IS '删除标记：0-未删除，1-已删除';

ALTER TABLE hotpot_auth.sys_permission ADD CONSTRAINT uk_permission_code UNIQUE (permission_code);
CREATE INDEX idx_parent_id ON hotpot_auth.sys_permission (parent_id);
CREATE INDEX idx_permission_type ON hotpot_auth.sys_permission (permission_type);
CREATE INDEX idx_status ON hotpot_auth.sys_permission (status);
CREATE INDEX idx_sort ON hotpot_auth.sys_permission (sort);

-- Insert data: sys_permission
INSERT INTO hotpot_auth.sys_permission (parent_id, permission_name, permission_code, permission_type, path, component, icon, redirect, is_hidden, is_cache, is_affix, is_external, sort, status, is_system, description, create_by, create_time, update_by, update_time, deleted)
VALUES 
(0, '系统管理', 'system', 1, '/system', 'Layout', 'setting', NULL, 0, 1, 0, 0, 1, 1, 1, '系统管理模块', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(1, '用户管理', 'system:user', 1, '/system/user', 'system/user/index', 'user', NULL, 0, 1, 0, 0, 1, 1, 1, '用户管理', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(2, '用户查询', 'system:user:query', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 1, 1, 1, '用户查询权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(2, '用户新增', 'system:user:add', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 2, 1, 1, '用户新增权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(2, '用户编辑', 'system:user:edit', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 3, 1, 1, '用户编辑权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(2, '用户删除', 'system:user:delete', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 4, 1, 1, '用户删除权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(2, '用户导出', 'system:user:export', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 5, 1, 1, '用户导出权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(1, '角色管理', 'system:role', 1, '/system/role', 'system/role/index', 'team', NULL, 0, 1, 0, 0, 2, 1, 1, '角色管理', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(8, '角色查询', 'system:role:query', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 1, 1, 1, '角色查询权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(8, '角色新增', 'system:role:add', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 2, 1, 1, '角色新增权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(8, '角色编辑', 'system:role:edit', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 3, 1, 1, '角色编辑权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(8, '角色删除', 'system:role:delete', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 4, 1, 1, '角色删除权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(8, '角色分配权限', 'system:role:assign', 2, NULL, NULL, NULL, NULL, 0, 1, 0, 0, 5, 1, 1, '角色分配权限权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
(1, '权限管理', 'system:permission', 1, '/system/permission', 'system/permission/index', 'lock', NULL, 0, 1, 0, 0, 3, 1, 1, '权限管理', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0);

-- Create table: sys_resource
CREATE TABLE hotpot_auth.sys_resource (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  resource_name VARCHAR(100) NOT NULL,
  resource_code VARCHAR(100) NOT NULL,
  resource_type SMALLINT NOT NULL,
  resource_path VARCHAR(255) DEFAULT NULL,
  http_method VARCHAR(10) DEFAULT NULL,
  group_id BIGINT DEFAULT NULL,
  is_whitelist SMALLINT DEFAULT 0,
  is_blacklist SMALLINT DEFAULT 0,
  rate_limit_enabled SMALLINT DEFAULT 0,
  rate_limit_count INTEGER DEFAULT 100,
  rate_limit_period INTEGER DEFAULT 60,
  metadata TEXT,
  description VARCHAR(500) DEFAULT NULL,
  status SMALLINT DEFAULT 1,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT NULL,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT DEFAULT 0
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_resource.id IS '资源ID';
COMMENT ON COLUMN hotpot_auth.sys_resource.resource_name IS '资源名称';
COMMENT ON COLUMN hotpot_auth.sys_resource.resource_code IS '资源编码';
COMMENT ON COLUMN hotpot_auth.sys_resource.resource_type IS '资源类型：1-API接口，2-页面路由，3-按钮，4-数据字段';
COMMENT ON COLUMN hotpot_auth.sys_resource.resource_path IS '资源路径';
COMMENT ON COLUMN hotpot_auth.sys_resource.http_method IS 'HTTP方法：GET,POST,PUT,DELETE等';
COMMENT ON COLUMN hotpot_auth.sys_resource.group_id IS '资源分组ID';
COMMENT ON COLUMN hotpot_auth.sys_resource.is_whitelist IS '是否白名单：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_resource.is_blacklist IS '是否黑名单：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_resource.rate_limit_enabled IS '是否启用限流：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_resource.rate_limit_count IS '限流次数';
COMMENT ON COLUMN hotpot_auth.sys_resource.rate_limit_period IS '限流周期（秒）';
COMMENT ON COLUMN hotpot_auth.sys_resource.metadata IS '元数据（JSON格式）';
COMMENT ON COLUMN hotpot_auth.sys_resource.description IS '描述';
COMMENT ON COLUMN hotpot_auth.sys_resource.status IS '状态：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_resource.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_resource.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_resource.update_by IS '更新人ID';
COMMENT ON COLUMN hotpot_auth.sys_resource.update_time IS '更新时间';
COMMENT ON COLUMN hotpot_auth.sys_resource.deleted IS '删除标记：0-未删除，1-已删除';

ALTER TABLE hotpot_auth.sys_resource ADD CONSTRAINT uk_resource_code UNIQUE (resource_code);
CREATE INDEX idx_resource_type ON hotpot_auth.sys_resource (resource_type);
CREATE INDEX idx_group_id ON hotpot_auth.sys_resource (group_id);
CREATE INDEX idx_status ON hotpot_auth.sys_resource (status);

-- Insert data: sys_resource
INSERT INTO hotpot_auth.sys_resource (resource_name, resource_code, resource_type, resource_path, http_method, group_id, is_whitelist, is_blacklist, rate_limit_enabled, rate_limit_count, rate_limit_period, metadata, description, status, create_by, create_time, update_by, update_time, deleted)
VALUES 
('用户登录', 'auth:login', 1, '/api/auth/login', 'POST', 1, 1, 0, 1, 10, 60, NULL, '用户登录接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('用户注册', 'auth:register', 1, '/api/auth/register', 'POST', 1, 1, 0, 1, 5, 60, NULL, '用户注册接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('用户登出', 'auth:logout', 1, '/api/auth/logout', 'POST', 1, 0, 0, 0, 0, 0, NULL, '用户登出接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('刷新Token', 'auth:refresh', 1, '/api/auth/refresh-token', 'POST', 1, 1, 0, 1, 20, 60, NULL, '刷新Token接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('获取用户信息', 'auth:user-info', 1, '/api/auth/user-info', 'GET', 1, 0, 0, 0, 0, 0, NULL, '获取用户信息接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('获取用户权限', 'auth:permissions', 1, '/api/auth/permissions', 'GET', 1, 0, 0, 0, 0, 0, NULL, '获取用户权限接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('获取角色列表', 'role:list', 1, '/api/roles', 'GET', 3, 0, 0, 0, 0, 0, NULL, '获取角色列表接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('创建角色', 'role:create', 1, '/api/roles', 'POST', 3, 0, 0, 0, 0, 0, NULL, '创建角色接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('更新角色', 'role:update', 1, '/api/roles/{id}', 'PUT', 3, 0, 0, 0, 0, 0, NULL, '更新角色接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('删除角色', 'role:delete', 1, '/api/roles/{id}', 'DELETE', 3, 0, 0, 0, 0, 0, NULL, '删除角色接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('获取角色权限', 'role:permissions', 1, '/api/roles/{id}/permissions', 'GET', 3, 0, 0, 0, 0, 0, NULL, '获取角色权限接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('分配角色权限', 'role:assign-permissions', 1, '/api/roles/{id}/permissions', 'POST', 3, 0, 0, 0, 0, 0, NULL, '分配角色权限接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('获取权限列表', 'permission:list', 1, '/api/permissions', 'GET', 4, 0, 0, 0, 0, 0, NULL, '获取权限列表接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('创建权限', 'permission:create', 1, '/api/permissions', 'POST', 4, 0, 0, 0, 0, 0, NULL, '创建权限接口', 1, NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0);

-- Create table: sys_resource_access_log
CREATE TABLE hotpot_auth.sys_resource_access_log (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  resource_id BIGINT DEFAULT NULL,
  resource_code VARCHAR(100) DEFAULT NULL,
  user_id BIGINT DEFAULT NULL,
  username VARCHAR(50) DEFAULT NULL,
  access_ip VARCHAR(50) DEFAULT NULL,
  access_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  http_method VARCHAR(10) DEFAULT NULL,
  request_path VARCHAR(255) DEFAULT NULL,
  response_status INTEGER DEFAULT NULL,
  response_time INTEGER DEFAULT NULL,
  is_success SMALLINT DEFAULT 1,
  error_message VARCHAR(500) DEFAULT NULL,
  user_agent VARCHAR(500) DEFAULT NULL
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.resource_id IS '资源ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.resource_code IS '资源编码';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.user_id IS '用户ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.username IS '用户名';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.access_ip IS '访问IP';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.access_time IS '访问时间';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.http_method IS 'HTTP方法';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.request_path IS '请求路径';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.response_status IS '响应状态码';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.response_time IS '响应时间（毫秒）';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.is_success IS '是否成功：0-失败，1-成功';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.error_message IS '错误信息';
COMMENT ON COLUMN hotpot_auth.sys_resource_access_log.user_agent IS 'User-Agent';

CREATE INDEX idx_resource_id ON hotpot_auth.sys_resource_access_log (resource_id);
CREATE INDEX idx_user_id ON hotpot_auth.sys_resource_access_log (user_id);
CREATE INDEX idx_access_time ON hotpot_auth.sys_resource_access_log (access_time);
CREATE INDEX idx_is_success ON hotpot_auth.sys_resource_access_log (is_success);

-- Create table: sys_resource_group
CREATE TABLE hotpot_auth.sys_resource_group (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  group_name VARCHAR(50) NOT NULL,
  group_code VARCHAR(50) NOT NULL,
  description VARCHAR(500) DEFAULT NULL,
  sort INTEGER DEFAULT 0,
  status SMALLINT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_resource_group.id IS '分组ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_group.group_name IS '分组名称';
COMMENT ON COLUMN hotpot_auth.sys_resource_group.group_code IS '分组编码';
COMMENT ON COLUMN hotpot_auth.sys_resource_group.description IS '描述';
COMMENT ON COLUMN hotpot_auth.sys_resource_group.sort IS '排序';
COMMENT ON COLUMN hotpot_auth.sys_resource_group.status IS '状态：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_resource_group.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_resource_group.update_time IS '更新时间';

ALTER TABLE hotpot_auth.sys_resource_group ADD CONSTRAINT uk_group_code UNIQUE (group_code);
CREATE INDEX idx_sort ON hotpot_auth.sys_resource_group (sort);

-- Insert data: sys_resource_group
INSERT INTO hotpot_auth.sys_resource_group (group_name, group_code, description, sort, status, create_time, update_time)
VALUES 
('认证接口', 'auth-api', '用户认证相关接口', 1, 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('用户接口', 'user-api', '用户管理相关接口', 2, 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('角色接口', 'role-api', '角色管理相关接口', 3, 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('权限接口', 'permission-api', '权限管理相关接口', 4, 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16'),
('资源接口', 'resource-api', '资源管理相关接口', 5, 1, '2026-03-07 11:52:16', '2026-03-07 11:52:16');

-- Create table: sys_resource_permission
CREATE TABLE hotpot_auth.sys_resource_permission (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  resource_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  priority INTEGER DEFAULT 0,
  inherit SMALLINT DEFAULT 0,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_resource_permission.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_permission.resource_id IS '资源ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_permission.permission_id IS '权限ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_permission.priority IS '优先级';
COMMENT ON COLUMN hotpot_auth.sys_resource_permission.inherit IS '是否继承：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_resource_permission.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_permission.create_time IS '创建时间';

ALTER TABLE hotpot_auth.sys_resource_permission ADD CONSTRAINT uk_resource_permission UNIQUE (resource_id, permission_id);
CREATE INDEX idx_resource_id ON hotpot_auth.sys_resource_permission (resource_id);
CREATE INDEX idx_permission_id ON hotpot_auth.sys_resource_permission (permission_id);

-- Create table: sys_resource_version
CREATE TABLE hotpot_auth.sys_resource_version (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  resource_id BIGINT NOT NULL,
  version VARCHAR(20) NOT NULL,
  version_name VARCHAR(50) DEFAULT NULL,
  resource_data TEXT NOT NULL,
  change_log VARCHAR(500) DEFAULT NULL,
  is_current SMALLINT DEFAULT 0,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_resource_version.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.resource_id IS '资源ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.version IS '版本号';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.version_name IS '版本名称';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.resource_data IS '资源数据（JSON格式）';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.change_log IS '变更日志';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.is_current IS '是否当前版本：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_resource_version.create_time IS '创建时间';

CREATE INDEX idx_resource_id ON hotpot_auth.sys_resource_version (resource_id);
CREATE INDEX idx_version ON hotpot_auth.sys_resource_version (version);
CREATE INDEX idx_is_current ON hotpot_auth.sys_resource_version (is_current);

-- Create table: sys_role
CREATE TABLE hotpot_auth.sys_role (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  role_name VARCHAR(50) NOT NULL,
  role_code VARCHAR(50) NOT NULL,
  role_type SMALLINT DEFAULT 1,
  data_scope SMALLINT DEFAULT 1,
  data_scope_dept_ids VARCHAR(500) DEFAULT NULL,
  sort INTEGER DEFAULT 0,
  status SMALLINT DEFAULT 1,
  is_system SMALLINT DEFAULT 0,
  description VARCHAR(500) DEFAULT NULL,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT NULL,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT DEFAULT 0
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_role.id IS '角色ID';
COMMENT ON COLUMN hotpot_auth.sys_role.role_name IS '角色名称';
COMMENT ON COLUMN hotpot_auth.sys_role.role_code IS '角色编码';
COMMENT ON COLUMN hotpot_auth.sys_role.role_type IS '角色类型：1-系统角色，2-业务角色';
COMMENT ON COLUMN hotpot_auth.sys_role.data_scope IS '数据权限范围：1-全部，2-自定义，3-本部门，4-本部门及以下，5-仅本人';
COMMENT ON COLUMN hotpot_auth.sys_role.data_scope_dept_ids IS '数据权限部门ID列表（逗号分隔）';
COMMENT ON COLUMN hotpot_auth.sys_role.sort IS '排序';
COMMENT ON COLUMN hotpot_auth.sys_role.status IS '状态：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_role.is_system IS '是否系统角色：0-否，1-是';
COMMENT ON COLUMN hotpot_auth.sys_role.description IS '描述';
COMMENT ON COLUMN hotpot_auth.sys_role.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_role.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_role.update_by IS '更新人ID';
COMMENT ON COLUMN hotpot_auth.sys_role.update_time IS '更新时间';
COMMENT ON COLUMN hotpot_auth.sys_role.deleted IS '删除标记：0-未删除，1-已删除';

ALTER TABLE hotpot_auth.sys_role ADD CONSTRAINT uk_role_code UNIQUE (role_code);
CREATE INDEX idx_status ON hotpot_auth.sys_role (status);
CREATE INDEX idx_sort ON hotpot_auth.sys_role (sort);

-- Insert data: sys_role
INSERT INTO hotpot_auth.sys_role (role_name, role_code, role_type, data_scope, data_scope_dept_ids, sort, status, is_system, description, create_by, create_time, update_by, update_time, deleted)
VALUES 
('超级管理员', 'ROLE_SUPER_ADMIN', 1, 1, NULL, 1, 1, 1, '系统超级管理员，拥有所有权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('管理员', 'ROLE_ADMIN', 1, 2, NULL, 2, 1, 1, '系统管理员，拥有大部分权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0),
('普通用户', 'ROLE_USER', 2, 5, NULL, 3, 1, 1, '普通用户，拥有基本权限', NULL, '2026-03-07 11:52:16', NULL, '2026-03-07 11:52:16', 0);

-- Create table: sys_role_permission
CREATE TABLE hotpot_auth.sys_role_permission (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_role_permission.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_role_permission.role_id IS '角色ID';
COMMENT ON COLUMN hotpot_auth.sys_role_permission.permission_id IS '权限ID';
COMMENT ON COLUMN hotpot_auth.sys_role_permission.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_role_permission.create_time IS '创建时间';

ALTER TABLE hotpot_auth.sys_role_permission ADD CONSTRAINT uk_role_permission UNIQUE (role_id, permission_id);
CREATE INDEX idx_role_id ON hotpot_auth.sys_role_permission (role_id);
CREATE INDEX idx_permission_id ON hotpot_auth.sys_role_permission (permission_id);

-- Insert data: sys_role_permission
INSERT INTO hotpot_auth.sys_role_permission (role_id, permission_id, create_by, create_time)
VALUES 
(1, 1, NULL, '2026-03-07 11:52:16'),
(1, 2, NULL, '2026-03-07 11:52:16'),
(1, 3, NULL, '2026-03-07 11:52:16'),
(1, 4, NULL, '2026-03-07 11:52:16'),
(1, 5, NULL, '2026-03-07 11:52:16'),
(1, 6, NULL, '2026-03-07 11:52:16'),
(1, 7, NULL, '2026-03-07 11:52:16'),
(1, 8, NULL, '2026-03-07 11:52:16'),
(1, 9, NULL, '2026-03-07 11:52:16'),
(1, 10, NULL, '2026-03-07 11:52:16'),
(1, 11, NULL, '2026-03-07 11:52:16'),
(1, 12, NULL, '2026-03-07 11:52:16'),
(1, 13, NULL, '2026-03-07 11:52:16'),
(1, 14, NULL, '2026-03-07 11:52:16'),
(1, 15, NULL, '2026-03-07 11:52:16'),
(1, 16, NULL, '2026-03-07 11:52:16'),
(1, 17, NULL, '2026-03-07 11:52:16'),
(1, 18, NULL, '2026-03-07 11:52:16'),
(1, 19, NULL, '2026-03-07 11:52:16'),
(1, 20, NULL, '2026-03-07 11:52:16'),
(1, 21, NULL, '2026-03-07 11:52:16'),
(1, 22, NULL, '2026-03-07 11:52:16'),
(1, 23, NULL, '2026-03-07 11:52:16'),
(1, 24, NULL, '2026-03-07 11:52:16'),
(1, 25, NULL, '2026-03-07 11:52:16'),
(1, 26, NULL, '2026-03-07 11:52:16'),
(1, 27, NULL, '2026-03-07 11:52:16'),
(1, 28, NULL, '2026-03-07 11:52:16'),
(1, 29, NULL, '2026-03-07 11:52:16'),
(2, 1, NULL, '2026-03-07 11:52:16'),
(2, 2, NULL, '2026-03-07 11:52:16'),
(2, 3, NULL, '2026-03-07 11:52:16'),
(2, 4, NULL, '2026-03-07 11:52:16'),
(2, 5, NULL, '2026-03-07 11:52:16'),
(2, 6, NULL, '2026-03-07 11:52:16'),
(2, 7, NULL, '2026-03-07 11:52:16'),
(2, 8, NULL, '2026-03-07 11:52:16'),
(2, 9, NULL, '2026-03-07 11:52:16'),
(2, 10, NULL, '2026-03-07 11:52:16'),
(2, 11, NULL, '2026-03-07 11:52:16'),
(2, 12, NULL, '2026-03-07 11:52:16'),
(2, 13, NULL, '2026-03-07 11:52:16'),
(2, 14, NULL, '2026-03-07 11:52:16'),
(2, 15, NULL, '2026-03-07 11:52:16'),
(2, 16, NULL, '2026-03-07 11:52:16'),
(2, 17, NULL, '2026-03-07 11:52:16'),
(2, 18, NULL, '2026-03-07 11:52:16'),
(2, 19, NULL, '2026-03-07 11:52:16'),
(2, 20, NULL, '2026-03-07 11:52:16'),
(2, 21, NULL, '2026-03-07 11:52:16'),
(2, 22, NULL, '2026-03-07 11:52:16'),
(2, 23, NULL, '2026-03-07 11:52:16'),
(2, 24, NULL, '2026-03-07 11:52:16'),
(2, 25, NULL, '2026-03-07 11:52:16');

-- Create table: sys_sms_code
CREATE TABLE hotpot_auth.sys_sms_code (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  phone VARCHAR(20) NOT NULL,
  code VARCHAR(10) NOT NULL,
  code_type VARCHAR(20) NOT NULL,
  ip VARCHAR(50) DEFAULT NULL,
  expire_time TIMESTAMP NOT NULL,
  used SMALLINT DEFAULT 0,
  use_time TIMESTAMP DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_sms_code.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.phone IS '手机号';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.code IS '验证码';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.code_type IS '验证码类型：login-登录，register-注册，reset-重置密码';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.ip IS '请求IP';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.expire_time IS '过期时间';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.used IS '是否已使用：0-未使用，1-已使用';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.use_time IS '使用时间';
COMMENT ON COLUMN hotpot_auth.sys_sms_code.create_time IS '创建时间';

CREATE INDEX idx_phone ON hotpot_auth.sys_sms_code (phone);
CREATE INDEX idx_expire_time ON hotpot_auth.sys_sms_code (expire_time);

-- Create table: sys_token_blacklist
CREATE TABLE hotpot_auth.sys_token_blacklist (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  token VARCHAR(500) NOT NULL,
  token_type VARCHAR(20) DEFAULT 'access',
  user_id BIGINT DEFAULT NULL,
  username VARCHAR(50) DEFAULT NULL,
  expiry_time TIMESTAMP DEFAULT NULL,
  blacklist_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  reason VARCHAR(200) DEFAULT NULL
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.token IS 'Token';
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.token_type IS 'Token类型：access-访问令牌，refresh-刷新令牌';
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.user_id IS '用户ID';
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.username IS '用户名';
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.expiry_time IS '过期时间';
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.blacklist_time IS '加入黑名单时间';
COMMENT ON COLUMN hotpot_auth.sys_token_blacklist.reason IS '加入黑名单原因';

ALTER TABLE hotpot_auth.sys_token_blacklist ADD CONSTRAINT uk_token UNIQUE (token);
CREATE INDEX idx_user_id ON hotpot_auth.sys_token_blacklist (user_id);
CREATE INDEX idx_expiry_time ON hotpot_auth.sys_token_blacklist (expiry_time);

-- Create table: sys_user
CREATE TABLE hotpot_auth.sys_user (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  nickname VARCHAR(50) DEFAULT NULL,
  avatar VARCHAR(255) DEFAULT NULL,
  email VARCHAR(100) DEFAULT NULL,
  phone VARCHAR(20) DEFAULT NULL,
  gender SMALLINT DEFAULT 0,
  birthday DATE DEFAULT NULL,
  status SMALLINT DEFAULT 1,
  account_non_expired SMALLINT DEFAULT 1,
  account_non_locked SMALLINT DEFAULT 1,
  credentials_non_expired SMALLINT DEFAULT 1,
  enabled SMALLINT DEFAULT 1,
  last_login_time TIMESTAMP DEFAULT NULL,
  last_login_ip VARCHAR(50) DEFAULT NULL,
  login_count INTEGER DEFAULT 0,
  register_source VARCHAR(50) DEFAULT NULL,
  remark VARCHAR(500) DEFAULT NULL,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT NULL,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  deleted SMALLINT DEFAULT 0
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_user.id IS '用户ID';
COMMENT ON COLUMN hotpot_auth.sys_user.username IS '用户名';
COMMENT ON COLUMN hotpot_auth.sys_user.password IS '密码（BCrypt加密）';
COMMENT ON COLUMN hotpot_auth.sys_user.nickname IS '昵称';
COMMENT ON COLUMN hotpot_auth.sys_user.avatar IS '头像URL';
COMMENT ON COLUMN hotpot_auth.sys_user.email IS '邮箱';
COMMENT ON COLUMN hotpot_auth.sys_user.phone IS '手机号';
COMMENT ON COLUMN hotpot_auth.sys_user.gender IS '性别：0-未知，1-男，2-女';
COMMENT ON COLUMN hotpot_auth.sys_user.birthday IS '生日';
COMMENT ON COLUMN hotpot_auth.sys_user.status IS '状态：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_user.account_non_expired IS '账号未过期：0-过期，1-未过期';
COMMENT ON COLUMN hotpot_auth.sys_user.account_non_locked IS '账号未锁定：0-锁定，1-未锁定';
COMMENT ON COLUMN hotpot_auth.sys_user.credentials_non_expired IS '凭证未过期：0-过期，1-未过期';
COMMENT ON COLUMN hotpot_auth.sys_user.enabled IS '账号启用：0-禁用，1-启用';
COMMENT ON COLUMN hotpot_auth.sys_user.last_login_time IS '最后登录时间';
COMMENT ON COLUMN hotpot_auth.sys_user.last_login_ip IS '最后登录IP';
COMMENT ON COLUMN hotpot_auth.sys_user.login_count IS '登录次数';
COMMENT ON COLUMN hotpot_auth.sys_user.register_source IS '注册来源';
COMMENT ON COLUMN hotpot_auth.sys_user.remark IS '备注';
COMMENT ON COLUMN hotpot_auth.sys_user.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_user.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_user.update_by IS '更新人ID';
COMMENT ON COLUMN hotpot_auth.sys_user.update_time IS '更新时间';
COMMENT ON COLUMN hotpot_auth.sys_user.deleted IS '删除标记：0-未删除，1-已删除';

ALTER TABLE hotpot_auth.sys_user ADD CONSTRAINT uk_username UNIQUE (username);
ALTER TABLE hotpot_auth.sys_user ADD CONSTRAINT uk_email UNIQUE (email);
ALTER TABLE hotpot_auth.sys_user ADD CONSTRAINT uk_phone UNIQUE (phone);
CREATE INDEX idx_status ON hotpot_auth.sys_user (status);
CREATE INDEX idx_create_time ON hotpot_auth.sys_user (create_time);

-- Insert data: sys_user
INSERT INTO hotpot_auth.sys_user (username, password, nickname, avatar, email, phone, gender, birthday, status, account_non_expired, account_non_locked, credentials_non_expired, enabled, last_login_time, last_login_ip, login_count, register_source, remark, create_by, create_time, update_by, update_time, deleted)
VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', NULL, 'admin@hotpot.com', '13800138000', 1, NULL, 1, 1, 1, 1, 1, '2026-03-15 21:18:44', NULL, 40, 'system', '系统超级管理员', NULL, '2026-03-07 11:52:16', NULL, '2026-03-08 17:08:27', 0),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '普通用户', NULL, 'user@hotpot.com', '13800138001', 1, NULL, 1, 1, 1, 1, 1, NULL, NULL, 0, 'system', '普通测试用户', NULL, '2026-03-07 11:52:16', NULL, '2026-03-08 17:08:27', 0);

-- Create table: sys_user_login_log
CREATE TABLE hotpot_auth.sys_user_login_log (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id BIGINT DEFAULT NULL,
  username VARCHAR(50) DEFAULT NULL,
  login_type VARCHAR(20) DEFAULT NULL,
  login_ip VARCHAR(50) DEFAULT NULL,
  login_location VARCHAR(100) DEFAULT NULL,
  browser VARCHAR(50) DEFAULT NULL,
  os VARCHAR(50) DEFAULT NULL,
  device VARCHAR(50) DEFAULT NULL,
  status SMALLINT DEFAULT 1,
  failure_reason VARCHAR(200) DEFAULT NULL,
  login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  logout_time TIMESTAMP DEFAULT NULL,
  session_id VARCHAR(100) DEFAULT NULL,
  user_agent VARCHAR(500) DEFAULT NULL
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.user_id IS '用户ID';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.username IS '用户名';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.login_type IS '登录类型：password-密码，sms-短信，oauth2-第三方';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.login_ip IS '登录IP';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.login_location IS '登录地点';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.browser IS '浏览器';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.os IS '操作系统';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.device IS '设备类型';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.status IS '登录状态：0-失败，1-成功';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.failure_reason IS '失败原因';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.login_time IS '登录时间';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.logout_time IS '登出时间';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.session_id IS '会话ID';
COMMENT ON COLUMN hotpot_auth.sys_user_login_log.user_agent IS 'User-Agent';

CREATE INDEX idx_user_id ON hotpot_auth.sys_user_login_log (user_id);
CREATE INDEX idx_username ON hotpot_auth.sys_user_login_log (username);
CREATE INDEX idx_login_time ON hotpot_auth.sys_user_login_log (login_time);
CREATE INDEX idx_status ON hotpot_auth.sys_user_login_log (status);

-- Create table: sys_user_profile
CREATE TABLE hotpot_auth.sys_user_profile (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id BIGINT NOT NULL,
  real_name VARCHAR(50) DEFAULT NULL,
  id_card VARCHAR(18) DEFAULT NULL,
  province VARCHAR(50) DEFAULT NULL,
  city VARCHAR(50) DEFAULT NULL,
  district VARCHAR(50) DEFAULT NULL,
  address VARCHAR(200) DEFAULT NULL,
  company VARCHAR(100) DEFAULT NULL,
  position VARCHAR(50) DEFAULT NULL,
  industry VARCHAR(50) DEFAULT NULL,
  website VARCHAR(100) DEFAULT NULL,
  bio VARCHAR(500) DEFAULT NULL,
  interests VARCHAR(500) DEFAULT NULL,
  language VARCHAR(10) DEFAULT 'zh-CN',
  timezone VARCHAR(50) DEFAULT 'Asia/Shanghai',
  notification_enabled SMALLINT DEFAULT 1,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_user_profile.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.user_id IS '用户ID';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.real_name IS '真实姓名';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.id_card IS '身份证号';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.province IS '省份';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.city IS '城市';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.district IS '区县';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.address IS '详细地址';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.company IS '公司';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.position IS '职位';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.industry IS '行业';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.website IS '个人网站';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.bio IS '个人简介';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.interests IS '兴趣爱好';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.language IS '语言偏好';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.timezone IS '时区';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.notification_enabled IS '通知开关：0-关闭，1-开启';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.create_time IS '创建时间';
COMMENT ON COLUMN hotpot_auth.sys_user_profile.update_time IS '更新时间';

ALTER TABLE hotpot_auth.sys_user_profile ADD CONSTRAINT uk_user_id UNIQUE (user_id);

-- Create table: sys_user_role
CREATE TABLE hotpot_auth.sys_user_role (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  priority INTEGER DEFAULT 0,
  create_by BIGINT DEFAULT NULL,
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Add comments to columns
COMMENT ON COLUMN hotpot_auth.sys_user_role.id IS 'ID';
COMMENT ON COLUMN hotpot_auth.sys_user_role.user_id IS '用户ID';
COMMENT ON COLUMN hotpot_auth.sys_user_role.role_id IS '角色ID';
COMMENT ON COLUMN hotpot_auth.sys_user_role.priority IS '优先级，数值越大优先级越高';
COMMENT ON COLUMN hotpot_auth.sys_user_role.create_by IS '创建人ID';
COMMENT ON COLUMN hotpot_auth.sys_user_role.create_time IS '创建时间';

ALTER TABLE hotpot_auth.sys_user_role ADD CONSTRAINT uk_user_role UNIQUE (user_id, role_id);
CREATE INDEX idx_user_id ON hotpot_auth.sys_user_role (user_id);
CREATE INDEX idx_role_id ON hotpot_auth.sys_user_role (role_id);

-- Insert data: sys_user_role
INSERT INTO hotpot_auth.sys_user_role (user_id, role_id, priority, create_by, create_time)
VALUES 
(1, 1, 100, NULL, '2026-03-07 11:52:16'),
(2, 3, 1, NULL, '2026-03-07 11:52:16');

-- Reset search path to default
RESET search_path;
