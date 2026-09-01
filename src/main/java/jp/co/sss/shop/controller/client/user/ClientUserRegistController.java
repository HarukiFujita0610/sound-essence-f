package jp.co.sss.shop.controller.client.user;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.ClientUserRegistForm;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.util.Constant;

/**
 * 会員登録機能(一般会員用)のコントローラクラス
 *
 * @author SystemShared
 *
 * TIPS: 運用管理者向けの会員登録機能(AdminUserRegistController)に類似した処理です。
 */
@Controller
public class ClientUserRegistController {

	/**
	 * 会員情報　リポジトリ
	 */
	@Autowired
	UserRepository userRepository;

	/**
	 * セッション
	 */
	@Autowired
	HttpSession session;

	/**
	 * 入力画面　初期化処理
	 * 「新規会員登録」リンクから遷移してきた際に、空の入力フォームをセッションに保持する
	 *
	 * @return "redirect:/client/user/regist/input" 入力画面　表示処理
	 */
	@RequestMapping(path = "/client/user/regist/input/init", method = RequestMethod.GET)
	public String registInputInit() {

		// 空の入力フォーム情報をセッションに保持
		session.setAttribute("clientUserRegistForm", new ClientUserRegistForm());
		session.removeAttribute("result");

		return "redirect:/client/user/regist/input";
	}

	/**
	 * 入力画面　表示処理(POST) 確認画面での戻るボタン押下後の処理
	 *
	 * @return "redirect:/client/user/regist/input" 入力画面　表示処理
	 */
	@RequestMapping(path = "/client/user/regist/input", method = RequestMethod.POST)
	public String registInput() {

		return "redirect:/client/user/regist/input";
	}

	/**
	 * 入力画面　表示処理(GET)
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/user/regist_input" 入力画面　表示
	 */
	@RequestMapping(path = "/client/user/regist/input", method = RequestMethod.GET)
	public String registInputShow(Model model) {

		ClientUserRegistForm form = (ClientUserRegistForm) session.getAttribute("clientUserRegistForm");
		if (form == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		BindingResult result = (BindingResult) session.getAttribute("result");
		if (result != null) {
			// セッションにエラー情報がある場合、エラー情報をスコープに設定
			model.addAttribute("org.springframework.validation.BindingResult.clientUserRegistForm", result);
			// セッションからエラー情報を削除
			session.removeAttribute("result");
		}

		// 入力フォーム情報をスコープに設定
		model.addAttribute("clientUserRegistForm", form);

		return "client/user/regist_input";
	}

	/**
	 * 登録入力確認　処理
	 *
	 * @param form 入力フォーム
	 * @param result 入力値チェックの結果
	 * @return
	 * 	入力値エラーあり："redirect:/client/user/regist/input" 入力画面　表示処理
	 * 	入力値エラーなし："redirect:/client/user/regist/check" 登録確認画面　表示処理
	 */
	@RequestMapping(path = "/client/user/regist/check", method = RequestMethod.POST)
	public String registCheck(@Valid @ModelAttribute ClientUserRegistForm form, BindingResult result) {

		// 入力フォーム情報をセッションに保持
		session.setAttribute("clientUserRegistForm", form);

		if (result.hasErrors()) {
			// 入力値にエラーがあった場合、エラー情報をセッションに保持
			session.setAttribute("result", result);
			// 入力画面　表示処理
			return "redirect:/client/user/regist/input";
		}

		// 登録確認画面　表示処理
		return "redirect:/client/user/regist/check";
	}

	/**
	 * 確認画面　表示処理
	 *
	 * @param model Viewとの値受渡し
	 * @return "client/user/regist_check" 確認画面　表示
	 */
	@RequestMapping(path = "/client/user/regist/check", method = RequestMethod.GET)
	public String registCheckShow(Model model) {

		ClientUserRegistForm form = (ClientUserRegistForm) session.getAttribute("clientUserRegistForm");
		if (form == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// 入力フォーム情報をスコープへ設定
		model.addAttribute("clientUserRegistForm", form);

		return "client/user/regist_check";
	}

	/**
	 * 情報登録処理
	 *
	 * @return "redirect:/client/user/regist/complete" 登録完了画面　表示処理
	 */
	@RequestMapping(path = "/client/user/regist/complete", method = RequestMethod.POST)
	public String registComplete() {

		// セッション保持情報から入力値再取得
		ClientUserRegistForm form = (ClientUserRegistForm) session.getAttribute("clientUserRegistForm");
		if (form == null) {
			// セッション情報がない場合、エラー
			return "redirect:/syserror";
		}

		// 会員情報を生成
		User user = new User();

		// 入力フォーム情報をエンティティに設定
		BeanUtils.copyProperties(form, user);

		// 権限はクライアントからの入力を信用せず、サーバー側で一般会員に固定する
		user.setAuthority(Constant.AUTH_CLIENT);

		// DB登録
		userRepository.save(user);

		// セッションから入力情報削除
		session.removeAttribute("clientUserRegistForm");

		// 登録完了画面　表示処理
		// 二重送信防止のためリダイレクトを行う
		return "redirect:/client/user/regist/complete";
	}

	/**
	 * 登録完了画面　表示処理
	 *
	 * @return "client/user/regist_complete" 登録完了画面　表示
	 */
	@RequestMapping(path = "/client/user/regist/complete", method = RequestMethod.GET)
	public String registCompleteShow() {

		return "client/user/regist_complete";
	}

}
