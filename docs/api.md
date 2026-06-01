# API 说明

| 方法 | 地址 | 用途 |
| --- | --- | --- |
| `GET` | `/api/health` | 服务健康检查 |
| `GET` | `/actuator/health` | Spring Boot Actuator 健康检查 |
| `GET` | `/api/venues?keyword=&type=` | 搜索场地 |
| `GET` | `/api/bookings?studentId=20260001` | 查询个人预约 |
| `POST` | `/api/bookings` | 新增预约 |
| `DELETE` | `/api/bookings/{id}` | 取消预约 |

新增预约示例：

```json
{
  "studentId": "20260001",
  "studentName": "张三",
  "venueId": 2,
  "bookingDate": "2026-06-10",
  "startTime": "09:00",
  "endTime": "10:00",
  "purpose": "课程项目讨论"
}
```
