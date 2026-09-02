package jp.co.sss.shop.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import jp.co.sss.shop.validator.EventValidator;

/**
 * イベント名重複チェックの独自アノテーション定義
 *
 * @author NOT_NULL
 */
@Target({ java.lang.annotation.ElementType.TYPE, java.lang.annotation.ElementType.ANNOTATION_TYPE,
		java.lang.annotation.ElementType.FIELD, java.lang.annotation.ElementType.METHOD,
		java.lang.annotation.ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Constraint(validatedBy = { EventValidator.class })
public @interface EventCheck {

	/**
	 * 入力チェックNGの場合のメッセージを設定
	 * @return 表示メッセージ
	 */
	String message() default "{eventListAdmin.duplicate.message}";

	/**
	 * 特定のバリデーショングループを設定(設定なし)
	 * @return バリデーショングループのクラスリスト
	 */
	Class<?>[] groups() default {};

	/**
	 * 検証対象データに対する属性や関連する情報を定義(処理定義なし)
	 * @return 対象となるオブジェクトのペイロード
	 */
	Class<? extends Payload>[] payload() default {};

	/**
	 * イベント名のフィールド名
	 * @return イベント名のフィールド名
	 */
	String fieldName() default "name";

	/**
	 * イベントIDのフィールド名
	 * @return イベントIDのフィールド名
	 */
	String fieldId() default "id";
}
