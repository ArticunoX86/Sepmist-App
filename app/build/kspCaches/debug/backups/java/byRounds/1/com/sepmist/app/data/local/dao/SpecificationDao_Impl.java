package com.sepmist.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.sepmist.app.data.local.entity.ProductSpecificationEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SpecificationDao_Impl implements SpecificationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProductSpecificationEntity> __insertionAdapterOfProductSpecificationEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteForProduct;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public SpecificationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProductSpecificationEntity = new EntityInsertionAdapter<ProductSpecificationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `product_specifications` (`id`,`productId`,`specKey`,`specValue`,`specUnit`,`displayOrder`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductSpecificationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProductId());
        statement.bindString(3, entity.getSpecKey());
        statement.bindString(4, entity.getSpecValue());
        statement.bindString(5, entity.getSpecUnit());
        statement.bindLong(6, entity.getDisplayOrder());
      }
    };
    this.__preparedStmtOfDeleteForProduct = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM product_specifications WHERE productId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM product_specifications";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ProductSpecificationEntity spec,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProductSpecificationEntity.insertAndReturnId(spec);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<ProductSpecificationEntity> specs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProductSpecificationEntity.insert(specs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteForProduct(final long productId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteForProduct.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, productId);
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
          __preparedStmtOfDeleteForProduct.release(_stmt);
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
  public Flow<List<ProductSpecificationEntity>> getSpecsForProduct(final long productId) {
    final String _sql = "SELECT * FROM product_specifications WHERE productId = ? ORDER BY displayOrder ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"product_specifications"}, new Callable<List<ProductSpecificationEntity>>() {
      @Override
      @NonNull
      public List<ProductSpecificationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfSpecKey = CursorUtil.getColumnIndexOrThrow(_cursor, "specKey");
          final int _cursorIndexOfSpecValue = CursorUtil.getColumnIndexOrThrow(_cursor, "specValue");
          final int _cursorIndexOfSpecUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "specUnit");
          final int _cursorIndexOfDisplayOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "displayOrder");
          final List<ProductSpecificationEntity> _result = new ArrayList<ProductSpecificationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductSpecificationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpSpecKey;
            _tmpSpecKey = _cursor.getString(_cursorIndexOfSpecKey);
            final String _tmpSpecValue;
            _tmpSpecValue = _cursor.getString(_cursorIndexOfSpecValue);
            final String _tmpSpecUnit;
            _tmpSpecUnit = _cursor.getString(_cursorIndexOfSpecUnit);
            final int _tmpDisplayOrder;
            _tmpDisplayOrder = _cursor.getInt(_cursorIndexOfDisplayOrder);
            _item = new ProductSpecificationEntity(_tmpId,_tmpProductId,_tmpSpecKey,_tmpSpecValue,_tmpSpecUnit,_tmpDisplayOrder);
            _result.add(_item);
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
  public Object getSpecsForProductSync(final long productId,
      final Continuation<? super List<ProductSpecificationEntity>> $completion) {
    final String _sql = "SELECT * FROM product_specifications WHERE productId = ? ORDER BY displayOrder ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ProductSpecificationEntity>>() {
      @Override
      @NonNull
      public List<ProductSpecificationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfSpecKey = CursorUtil.getColumnIndexOrThrow(_cursor, "specKey");
          final int _cursorIndexOfSpecValue = CursorUtil.getColumnIndexOrThrow(_cursor, "specValue");
          final int _cursorIndexOfSpecUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "specUnit");
          final int _cursorIndexOfDisplayOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "displayOrder");
          final List<ProductSpecificationEntity> _result = new ArrayList<ProductSpecificationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductSpecificationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpSpecKey;
            _tmpSpecKey = _cursor.getString(_cursorIndexOfSpecKey);
            final String _tmpSpecValue;
            _tmpSpecValue = _cursor.getString(_cursorIndexOfSpecValue);
            final String _tmpSpecUnit;
            _tmpSpecUnit = _cursor.getString(_cursorIndexOfSpecUnit);
            final int _tmpDisplayOrder;
            _tmpDisplayOrder = _cursor.getInt(_cursorIndexOfDisplayOrder);
            _item = new ProductSpecificationEntity(_tmpId,_tmpProductId,_tmpSpecKey,_tmpSpecValue,_tmpSpecUnit,_tmpDisplayOrder);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllSpecsSync(
      final Continuation<? super List<ProductSpecificationEntity>> $completion) {
    final String _sql = "SELECT * FROM product_specifications";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ProductSpecificationEntity>>() {
      @Override
      @NonNull
      public List<ProductSpecificationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfSpecKey = CursorUtil.getColumnIndexOrThrow(_cursor, "specKey");
          final int _cursorIndexOfSpecValue = CursorUtil.getColumnIndexOrThrow(_cursor, "specValue");
          final int _cursorIndexOfSpecUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "specUnit");
          final int _cursorIndexOfDisplayOrder = CursorUtil.getColumnIndexOrThrow(_cursor, "displayOrder");
          final List<ProductSpecificationEntity> _result = new ArrayList<ProductSpecificationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductSpecificationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpSpecKey;
            _tmpSpecKey = _cursor.getString(_cursorIndexOfSpecKey);
            final String _tmpSpecValue;
            _tmpSpecValue = _cursor.getString(_cursorIndexOfSpecValue);
            final String _tmpSpecUnit;
            _tmpSpecUnit = _cursor.getString(_cursorIndexOfSpecUnit);
            final int _tmpDisplayOrder;
            _tmpDisplayOrder = _cursor.getInt(_cursorIndexOfDisplayOrder);
            _item = new ProductSpecificationEntity(_tmpId,_tmpProductId,_tmpSpecKey,_tmpSpecValue,_tmpSpecUnit,_tmpDisplayOrder);
            _result.add(_item);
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
