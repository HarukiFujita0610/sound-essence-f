package jp.co.sss.shop.controller.login;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jp.co.sss.shop.bean.UserBean;
import jp.co.sss.shop.entity.User;
import jp.co.sss.shop.form.LoginForm;
import jp.co.sss.shop.repository.UserRepository;
import jp.co.sss.shop.util.Constant;

/**
 * ログイン機能のコントローラクラス
 *
 * @author SystemShared
 */
@Controller
public class LoginController {

	/**
	 * 会員情報
	 */
	final UserRepository userRepository;

	/**
	 * セッション情報
	 */
	final HttpSession session;

	LoginController(UserRepository userRepository, HttpSession session) {
		this.userRepository = userRepository;
		this.session = session;
	}

	/**
	 * ログイン処理
	 *
	 * @param form ログインフォーム
	 * @return "login" ログイン画面表示
	 */
	@RequestMapping(path = "/login", method = RequestMethod.GET)
	public String login(@ModelAttribute LoginForm form) {

		// セッション情報を無効にする
		session.invalidate();

		return "login";
	}

	/**
	 * ログイン処理
	 *
	 * @param form ログインフォーム
	 * @param result 入力チェック結果
	 * @return
			一般会員の場合 "redirect:/" トップ画面表示処理
			運用管理者、システム管理者の場合 "redirect:/adminmenu"管理者メニュー表示処理
	 */
	@RequestMapping(path = "/login", method = RequestMethod.POST)
	public String doLogin(@Valid @ModelAttribute LoginForm form, BindingResult result) {

		if(result.hasErrors()) {
			//入力値に誤りがあった場合
			//セッション情報を無効にして、ログイン画面再表示
			session.invalidate();
			return "login";
		}

		//1.データベースから入力されたメールアドレスとパスワードに一致するユーザーを検索
		User user = userRepository.findByEmailAndPassword(form.getEmail(),form.getPassword());

		if (user == null) {
			//一致するユーザーが存在しない(ログイン失敗)
			session.invalidate();
			return "login";
		}
		
		//  2. ログイン成功時、UserBeanにデータベースの値を詰め替えてセッションに格納
		UserBean userBean = new UserBean();
		userBean.setId(user.getId());
		userBean.setEmail(user.getEmail());
		userBean.setName(user.getName());
		userBean.setPhoneNumber(user.getPhoneNumber());
		userBean.setAuthority(user.getAuthority());

		session.setAttribute("user",userBean);

		Integer authority = userBean.getAuthority();
		if (authority.intValue() == Constant.AUTH_CLIENT) {
			return "redirect:/";
		} else {
		
			return "redirect:/admin/menu";

		}
	}

	/**
	 * 管理者メニュー表示処理
	 *
	 * @return "admin/menu" 管理者メニュー画面表示
	 */
	@RequestMapping(path = "/admin/menu", method = RequestMethod.GET)
	public String showAdminMenu() {

		// 管理者用メニュー画面表示
		return "admin/admin_menu";
	}

}
