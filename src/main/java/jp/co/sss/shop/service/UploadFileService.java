package jp.co.sss.shop.service;

import java.io.IOException;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * 画像・音声ファイルのアップロード/取得を行うサービスのインタフェース
 * ローカル環境では{@link LocalUploadFileService}、AWS環境では{@link S3UploadFileService}が
 * 有効化されたプロファイルに応じて自動的に選択される。
 *
 * @author System Shared
 */
public interface UploadFileService {

	/**
	 * ファイルのアップロードを行う処理
	 * @param upfile アップロード対象のファイル
	 * @return 正常にアップロードできた場合:ファイル名 失敗もしくはサイズ0バイトの場合:null
	 */
	String saveUploadFile(MultipartFile upfile);

	/**
	 * アップロード済みのファイルを取得する処理
	 * @param fileName 取得対象のファイル名
	 * @return 対象ファイルが存在する場合:Resource 存在しない場合:null
	 * @throws IOException ファイルの取得に失敗した場合
	 */
	Resource loadAsResource(String fileName) throws IOException;

	/**
	 * ファイルの再生/表示用URLを取得する処理
	 * ローカル環境ではアプリ経由の相対パス、AWS環境では有効期限付きの署名付きURLを返す
	 * @param fileName 対象のファイル名
	 * @return fileNameがnullの場合:null それ以外:再生/表示用URL
	 */
	String getPlaybackUrl(String fileName);

	/**
	 * ファイルのダウンロード用に、リダイレクト先の署名付きURLを取得する処理
	 * ローカル環境ではリダイレクト方式を用いないため常にnullを返す(呼び出し側は
	 * アプリ経由のストリーミング配信にフォールバックすること)。
	 * AWS環境では、対象ファイルの存在確認を行った上で、有効期限付きの署名付きURLを発行する。
	 * @param fileName 取得対象のファイル名
	 * @param attachmentFileName ダウンロード時にブラウザへ表示させるファイル名(Content-Disposition用)
	 * @return リダイレクト方式が使えない場合、または対象ファイルが存在しない場合:null それ以外:署名付きURL
	 */
	String getDownloadRedirectUrl(String fileName, String attachmentFileName);

}
