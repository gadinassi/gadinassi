# TASE Derivatives Vaadin App

יישום Java + Vaadin שמתחבר ל-API של הבורסה (TASE), שולף את ערך המדד, מציג נגזרים, ומסנן רק נגזרים עם Strike במרחק של ±100 נקודות מהמדד.

## דרישות

- Java 21
- Maven 3.9+
- טוקן גישה ל-TASE API

## הגדרה

עדכן את `src/main/resources/application.yml` לפי ההגדרות המדויקות במדריך API של הבורסה:

- `tase.api.base-url`
- `tase.api.token`
- `tase.api.index-path`
- `tase.api.derivatives-path`
- `tase.api.index-code`
- שמות השדות במענה אם נדרש (`*-field`)

> לא הייתה גישה ישירה ל-PDF שסיפקת מתוך סביבת ההרצה, ולכן הנתיבים/שדות בברירת המחדל הם תבנית שניתנת להתאמה מהירה.

## הרצה

```bash
mvn spring-boot:run
```

פתח דפדפן ב-`http://localhost:8080`.

## מה המערכת מציגה

- ערך מדד עדכני
- טווח סינון: `index-100` עד `index+100`
- טבלת נגזרים בטווח, כולל:
  - סימבול
  - שם חוזה
  - סוג אופציה
  - Strike
  - תאריך פקיעה
