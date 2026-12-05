package com.sepmist.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.sepmist.app.data.local.entity.CompanySettingsEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CompanySettingsDao_Impl implements CompanySettingsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CompanySettingsEntity> __insertionAdapterOfCompanySettingsEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public CompanySettingsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCompanySettingsEntity = new EntityInsertionAdapter<CompanySettingsEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `company_settings` (`id`,`companyName`,`tagLine`,`logoRelativePath`,`address`,`gstin`,`pan`,`email`,`phone`,`website`,`defaultTaxRate`,`currencySymbol`,`quotationPrefix`,`standardTerms`,`adminPinHash`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CompanySettingsEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getCompanyName());
        statement.bindString(3, entity.getTagLine());
        if (entity.getLogoRelativePath() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getLogoRelativePath());
        }
        statement.bindString(5, entity.getAddress());
        statement.bindString(6, entity.getGstin());
        statement.bindString(7, entity.getPan());
        statement.bindString(8, entity.getEmail());
        statement.bindString(9, entity.getPhone());
        statement.bindString(10, entity.getWebsite());
        statement.bindDouble(11, entity.getDefaultTaxRate());
        statement.bindString(12, entity.getCurrencySymbol());
        statement.bindString(13, entity.getQuotationPrefix());
        statement.bindString(14, entity.getStandardTerms());
        statement.bindString(15, entity.getAdminPinHash());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM company_settings";
        return _query;
      }
    };
  }

  @Override
  public Object insertOrUpdate(final CompanySettingsEntity settings,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCompanySettingsEntity.insert(settings);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<CompanySettingsEntity> getSettings() {
    final String _sql = "SELECT * FROM company_settings WHERE id = 1 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"company_settings"}, new Callable<CompanySettingsEntity>() {
      @Override
      @Nullable
      public CompanySettingsEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCompanyName = CursorUtil.getColumnIndexOrThrow(_cursor, "companyName");
          final int _cursorIndexOfTagLine = CursorUtil.getColumnIndexOrThrow(_cursor, "tagLine");
          final int _cursorIndexOfLogoRelativePath = CursorUtil.getColumnIndexOrThrow(_cursor, "logoRelativePath");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfGstin = CursorUtil.getColumnIndexOrThrow(_cursor, "gstin");
          final int _cursorIndexOfPan = CursorUtil.getColumnIndexOrThrow(_cursor, "pan");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfWebsite = CursorUtil.getColumnIndexOrThrow(_cursor, "website");
          final int _cursorIndexOfDefaultTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "defaultTaxRate");
          final int _cursorIndexOfCurrencySymbol = CursorUtil.getColumnIndexOrThrow(_cursor, "currencySymbol");
          final int _cursorIndexOfQuotationPrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationPrefix");
          final int _cursorIndexOfStandardTerms = CursorUtil.getColumnIndexOrThrow(_cursor, "standardTerms");
          final int _cursorIndexOfAdminPinHash = CursorUtil.getColumnIndexOrThrow(_cursor, "adminPinHash");
          final CompanySettingsEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCompanyName;
            _tmpCompanyName = _cursor.getString(_cursorIndexOfCompanyName);
            final String _tmpTagLine;
            _tmpTagLine = _cursor.getString(_cursorIndexOfTagLine);
            final String _tmpLogoRelativePath;
            if (_cursor.isNull(_cursorIndexOfLogoRelativePath)) {
              _tmpLogoRelativePath = null;
            } else {
              _tmpLogoRelativePath = _cursor.getString(_cursorIndexOfLogoRelativePath);
            }
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpGstin;
            _tmpGstin = _cursor.getString(_cursorIndexOfGstin);
            final String _tmpPan;
            _tmpPan = _cursor.getString(_cursorIndexOfPan);
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpWebsite;
            _tmpWebsite = _cursor.getString(_cursorIndexOfWebsite);
            final double _tmpDefaultTaxRate;
            _tmpDefaultTaxRate = _cursor.getDouble(_cursorIndexOfDefaultTaxRate);
            final String _tmpCurrencySymbol;
            _tmpCurrencySymbol = _cursor.getString(_cursorIndexOfCurrencySymbol);
            final String _tmpQuotationPrefix;
            _tmpQuotationPrefix = _cursor.getString(_cursorIndexOfQuotationPrefix);
            final String _tmpStandardTerms;
            _tmpStandardTerms = _cursor.getString(_cursorIndexOfStandardTerms);
            final String _tmpAdminPinHash;
            _tmpAdminPinHash = _cursor.getString(_cursorIndexOfAdminPinHash);
            _result = new CompanySettingsEntity(_tmpId,_tmpCompanyName,_tmpTagLine,_tmpLogoRelativePath,_tmpAddress,_tmpGstin,_tmpPan,_tmpEmail,_tmpPhone,_tmpWebsite,_tmpDefaultTaxRate,_tmpCurrencySymbol,_tmpQuotationPrefix,_tmpStandardTerms,_tmpAdminPinHash);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getSettingsSync(final Continuation<? super CompanySettingsEntity> $completion) {
    final String _sql = "SELECT * FROM company_settings WHERE id = 1 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CompanySettingsEntity>() {
      @Override
      @Nullable
      public CompanySettingsEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCompanyName = CursorUtil.getColumnIndexOrThrow(_cursor, "companyName");
          final int _cursorIndexOfTagLine = CursorUtil.getColumnIndexOrThrow(_cursor, "tagLine");
          final int _cursorIndexOfLogoRelativePath = CursorUtil.getColumnIndexOrThrow(_cursor, "logoRelativePath");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfGstin = CursorUtil.getColumnIndexOrThrow(_cursor, "gstin");
          final int _cursorIndexOfPan = CursorUtil.getColumnIndexOrThrow(_cursor, "pan");
          final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfWebsite = CursorUtil.getColumnIndexOrThrow(_cursor, "website");
          final int _cursorIndexOfDefaultTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "defaultTaxRate");
          final int _cursorIndexOfCurrencySymbol = CursorUtil.getColumnIndexOrThrow(_cursor, "currencySymbol");
          final int _cursorIndexOfQuotationPrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationPrefix");
          final int _cursorIndexOfStandardTerms = CursorUtil.getColumnIndexOrThrow(_cursor, "standardTerms");
          final int _cursorIndexOfAdminPinHash = CursorUtil.getColumnIndexOrThrow(_cursor, "adminPinHash");
          final CompanySettingsEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpCompanyName;
            _tmpCompanyName = _cursor.getString(_cursorIndexOfCompanyName);
            final String _tmpTagLine;
            _tmpTagLine = _cursor.getString(_cursorIndexOfTagLine);
            final String _tmpLogoRelativePath;
            if (_cursor.isNull(_cursorIndexOfLogoRelativePath)) {
              _tmpLogoRelativePath = null;
            } else {
              _tmpLogoRelativePath = _cursor.getString(_cursorIndexOfLogoRelativePath);
            }
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpGstin;
            _tmpGstin = _cursor.getString(_cursorIndexOfGstin);
            final String _tmpPan;
            _tmpPan = _cursor.getString(_cursorIndexOfPan);
            final String _tmpEmail;
            _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final String _tmpWebsite;
            _tmpWebsite = _cursor.getString(_cursorIndexOfWebsite);
            final double _tmpDefaultTaxRate;
            _tmpDefaultTaxRate = _cursor.getDouble(_cursorIndexOfDefaultTaxRate);
            final String _tmpCurrencySymbol;
            _tmpCurrencySymbol = _cursor.getString(_cursorIndexOfCurrencySymbol);
            final String _tmpQuotationPrefix;
            _tmpQuotationPrefix = _cursor.getString(_cursorIndexOfQuotationPrefix);
            final String _tmpStandardTerms;
            _tmpStandardTerms = _cursor.getString(_cursorIndexOfStandardTerms);
            final String _tmpAdminPinHash;
            _tmpAdminPinHash = _cursor.getString(_cursorIndexOfAdminPinHash);
            _result = new CompanySettingsEntity(_tmpId,_tmpCompanyName,_tmpTagLine,_tmpLogoRelativePath,_tmpAddress,_tmpGstin,_tmpPan,_tmpEmail,_tmpPhone,_tmpWebsite,_tmpDefaultTaxRate,_tmpCurrencySymbol,_tmpQuotationPrefix,_tmpStandardTerms,_tmpAdminPinHash);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
