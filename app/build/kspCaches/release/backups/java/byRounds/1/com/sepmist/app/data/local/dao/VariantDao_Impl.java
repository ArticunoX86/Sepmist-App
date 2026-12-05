package com.sepmist.app.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.sepmist.app.data.local.entity.ProductVariantEntity;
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
public final class VariantDao_Impl implements VariantDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProductVariantEntity> __insertionAdapterOfProductVariantEntity;

  private final EntityDeletionOrUpdateAdapter<ProductVariantEntity> __deletionAdapterOfProductVariantEntity;

  private final EntityDeletionOrUpdateAdapter<ProductVariantEntity> __updateAdapterOfProductVariantEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdatePrice;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public VariantDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProductVariantEntity = new EntityInsertionAdapter<ProductVariantEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `product_variants` (`id`,`productId`,`variantCode`,`variantName`,`materialId`,`dimensions`,`unitOfMeasure`,`unitPrice`,`isCustomConfigurable`,`activeStatus`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductVariantEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProductId());
        statement.bindString(3, entity.getVariantCode());
        statement.bindString(4, entity.getVariantName());
        statement.bindLong(5, entity.getMaterialId());
        statement.bindString(6, entity.getDimensions());
        statement.bindString(7, entity.getUnitOfMeasure());
        statement.bindDouble(8, entity.getUnitPrice());
        final int _tmp = entity.isCustomConfigurable() ? 1 : 0;
        statement.bindLong(9, _tmp);
        final int _tmp_1 = entity.getActiveStatus() ? 1 : 0;
        statement.bindLong(10, _tmp_1);
      }
    };
    this.__deletionAdapterOfProductVariantEntity = new EntityDeletionOrUpdateAdapter<ProductVariantEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `product_variants` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductVariantEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfProductVariantEntity = new EntityDeletionOrUpdateAdapter<ProductVariantEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `product_variants` SET `id` = ?,`productId` = ?,`variantCode` = ?,`variantName` = ?,`materialId` = ?,`dimensions` = ?,`unitOfMeasure` = ?,`unitPrice` = ?,`isCustomConfigurable` = ?,`activeStatus` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductVariantEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProductId());
        statement.bindString(3, entity.getVariantCode());
        statement.bindString(4, entity.getVariantName());
        statement.bindLong(5, entity.getMaterialId());
        statement.bindString(6, entity.getDimensions());
        statement.bindString(7, entity.getUnitOfMeasure());
        statement.bindDouble(8, entity.getUnitPrice());
        final int _tmp = entity.isCustomConfigurable() ? 1 : 0;
        statement.bindLong(9, _tmp);
        final int _tmp_1 = entity.getActiveStatus() ? 1 : 0;
        statement.bindLong(10, _tmp_1);
        statement.bindLong(11, entity.getId());
      }
    };
    this.__preparedStmtOfUpdatePrice = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE product_variants SET unitPrice = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM product_variants";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ProductVariantEntity variant,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProductVariantEntity.insertAndReturnId(variant);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<ProductVariantEntity> variants,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfProductVariantEntity.insert(variants);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final ProductVariantEntity variant,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfProductVariantEntity.handle(variant);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ProductVariantEntity variant,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfProductVariantEntity.handle(variant);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updatePrice(final long variantId, final double newPrice,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdatePrice.acquire();
        int _argIndex = 1;
        _stmt.bindDouble(_argIndex, newPrice);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, variantId);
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
          __preparedStmtOfUpdatePrice.release(_stmt);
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
  public Flow<List<ProductVariantEntity>> getVariantsForProduct(final long productId) {
    final String _sql = "SELECT * FROM product_variants WHERE productId = ? ORDER BY variantCode ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"product_variants"}, new Callable<List<ProductVariantEntity>>() {
      @Override
      @NonNull
      public List<ProductVariantEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantCode = CursorUtil.getColumnIndexOrThrow(_cursor, "variantCode");
          final int _cursorIndexOfVariantName = CursorUtil.getColumnIndexOrThrow(_cursor, "variantName");
          final int _cursorIndexOfMaterialId = CursorUtil.getColumnIndexOrThrow(_cursor, "materialId");
          final int _cursorIndexOfDimensions = CursorUtil.getColumnIndexOrThrow(_cursor, "dimensions");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfIsCustomConfigurable = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustomConfigurable");
          final int _cursorIndexOfActiveStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "activeStatus");
          final List<ProductVariantEntity> _result = new ArrayList<ProductVariantEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductVariantEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpVariantCode;
            _tmpVariantCode = _cursor.getString(_cursorIndexOfVariantCode);
            final String _tmpVariantName;
            _tmpVariantName = _cursor.getString(_cursorIndexOfVariantName);
            final long _tmpMaterialId;
            _tmpMaterialId = _cursor.getLong(_cursorIndexOfMaterialId);
            final String _tmpDimensions;
            _tmpDimensions = _cursor.getString(_cursorIndexOfDimensions);
            final String _tmpUnitOfMeasure;
            _tmpUnitOfMeasure = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final boolean _tmpIsCustomConfigurable;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustomConfigurable);
            _tmpIsCustomConfigurable = _tmp != 0;
            final boolean _tmpActiveStatus;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfActiveStatus);
            _tmpActiveStatus = _tmp_1 != 0;
            _item = new ProductVariantEntity(_tmpId,_tmpProductId,_tmpVariantCode,_tmpVariantName,_tmpMaterialId,_tmpDimensions,_tmpUnitOfMeasure,_tmpUnitPrice,_tmpIsCustomConfigurable,_tmpActiveStatus);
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
  public Flow<List<ProductVariantEntity>> getActiveVariantsForProduct(final long productId) {
    final String _sql = "SELECT * FROM product_variants WHERE productId = ? AND activeStatus = 1 ORDER BY variantCode ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"product_variants"}, new Callable<List<ProductVariantEntity>>() {
      @Override
      @NonNull
      public List<ProductVariantEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantCode = CursorUtil.getColumnIndexOrThrow(_cursor, "variantCode");
          final int _cursorIndexOfVariantName = CursorUtil.getColumnIndexOrThrow(_cursor, "variantName");
          final int _cursorIndexOfMaterialId = CursorUtil.getColumnIndexOrThrow(_cursor, "materialId");
          final int _cursorIndexOfDimensions = CursorUtil.getColumnIndexOrThrow(_cursor, "dimensions");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfIsCustomConfigurable = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustomConfigurable");
          final int _cursorIndexOfActiveStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "activeStatus");
          final List<ProductVariantEntity> _result = new ArrayList<ProductVariantEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductVariantEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpVariantCode;
            _tmpVariantCode = _cursor.getString(_cursorIndexOfVariantCode);
            final String _tmpVariantName;
            _tmpVariantName = _cursor.getString(_cursorIndexOfVariantName);
            final long _tmpMaterialId;
            _tmpMaterialId = _cursor.getLong(_cursorIndexOfMaterialId);
            final String _tmpDimensions;
            _tmpDimensions = _cursor.getString(_cursorIndexOfDimensions);
            final String _tmpUnitOfMeasure;
            _tmpUnitOfMeasure = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final boolean _tmpIsCustomConfigurable;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustomConfigurable);
            _tmpIsCustomConfigurable = _tmp != 0;
            final boolean _tmpActiveStatus;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfActiveStatus);
            _tmpActiveStatus = _tmp_1 != 0;
            _item = new ProductVariantEntity(_tmpId,_tmpProductId,_tmpVariantCode,_tmpVariantName,_tmpMaterialId,_tmpDimensions,_tmpUnitOfMeasure,_tmpUnitPrice,_tmpIsCustomConfigurable,_tmpActiveStatus);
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
  public Object getVariantsForProductSync(final long productId,
      final Continuation<? super List<ProductVariantEntity>> $completion) {
    final String _sql = "SELECT * FROM product_variants WHERE productId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ProductVariantEntity>>() {
      @Override
      @NonNull
      public List<ProductVariantEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantCode = CursorUtil.getColumnIndexOrThrow(_cursor, "variantCode");
          final int _cursorIndexOfVariantName = CursorUtil.getColumnIndexOrThrow(_cursor, "variantName");
          final int _cursorIndexOfMaterialId = CursorUtil.getColumnIndexOrThrow(_cursor, "materialId");
          final int _cursorIndexOfDimensions = CursorUtil.getColumnIndexOrThrow(_cursor, "dimensions");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfIsCustomConfigurable = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustomConfigurable");
          final int _cursorIndexOfActiveStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "activeStatus");
          final List<ProductVariantEntity> _result = new ArrayList<ProductVariantEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductVariantEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpVariantCode;
            _tmpVariantCode = _cursor.getString(_cursorIndexOfVariantCode);
            final String _tmpVariantName;
            _tmpVariantName = _cursor.getString(_cursorIndexOfVariantName);
            final long _tmpMaterialId;
            _tmpMaterialId = _cursor.getLong(_cursorIndexOfMaterialId);
            final String _tmpDimensions;
            _tmpDimensions = _cursor.getString(_cursorIndexOfDimensions);
            final String _tmpUnitOfMeasure;
            _tmpUnitOfMeasure = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final boolean _tmpIsCustomConfigurable;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustomConfigurable);
            _tmpIsCustomConfigurable = _tmp != 0;
            final boolean _tmpActiveStatus;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfActiveStatus);
            _tmpActiveStatus = _tmp_1 != 0;
            _item = new ProductVariantEntity(_tmpId,_tmpProductId,_tmpVariantCode,_tmpVariantName,_tmpMaterialId,_tmpDimensions,_tmpUnitOfMeasure,_tmpUnitPrice,_tmpIsCustomConfigurable,_tmpActiveStatus);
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
  public Object getVariantById(final long id,
      final Continuation<? super ProductVariantEntity> $completion) {
    final String _sql = "SELECT * FROM product_variants WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ProductVariantEntity>() {
      @Override
      @Nullable
      public ProductVariantEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantCode = CursorUtil.getColumnIndexOrThrow(_cursor, "variantCode");
          final int _cursorIndexOfVariantName = CursorUtil.getColumnIndexOrThrow(_cursor, "variantName");
          final int _cursorIndexOfMaterialId = CursorUtil.getColumnIndexOrThrow(_cursor, "materialId");
          final int _cursorIndexOfDimensions = CursorUtil.getColumnIndexOrThrow(_cursor, "dimensions");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfIsCustomConfigurable = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustomConfigurable");
          final int _cursorIndexOfActiveStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "activeStatus");
          final ProductVariantEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpVariantCode;
            _tmpVariantCode = _cursor.getString(_cursorIndexOfVariantCode);
            final String _tmpVariantName;
            _tmpVariantName = _cursor.getString(_cursorIndexOfVariantName);
            final long _tmpMaterialId;
            _tmpMaterialId = _cursor.getLong(_cursorIndexOfMaterialId);
            final String _tmpDimensions;
            _tmpDimensions = _cursor.getString(_cursorIndexOfDimensions);
            final String _tmpUnitOfMeasure;
            _tmpUnitOfMeasure = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final boolean _tmpIsCustomConfigurable;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustomConfigurable);
            _tmpIsCustomConfigurable = _tmp != 0;
            final boolean _tmpActiveStatus;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfActiveStatus);
            _tmpActiveStatus = _tmp_1 != 0;
            _result = new ProductVariantEntity(_tmpId,_tmpProductId,_tmpVariantCode,_tmpVariantName,_tmpMaterialId,_tmpDimensions,_tmpUnitOfMeasure,_tmpUnitPrice,_tmpIsCustomConfigurable,_tmpActiveStatus);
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

  @Override
  public Flow<List<ProductVariantEntity>> getAllVariants() {
    final String _sql = "SELECT * FROM product_variants ORDER BY variantCode ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"product_variants"}, new Callable<List<ProductVariantEntity>>() {
      @Override
      @NonNull
      public List<ProductVariantEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantCode = CursorUtil.getColumnIndexOrThrow(_cursor, "variantCode");
          final int _cursorIndexOfVariantName = CursorUtil.getColumnIndexOrThrow(_cursor, "variantName");
          final int _cursorIndexOfMaterialId = CursorUtil.getColumnIndexOrThrow(_cursor, "materialId");
          final int _cursorIndexOfDimensions = CursorUtil.getColumnIndexOrThrow(_cursor, "dimensions");
          final int _cursorIndexOfUnitOfMeasure = CursorUtil.getColumnIndexOrThrow(_cursor, "unitOfMeasure");
          final int _cursorIndexOfUnitPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPrice");
          final int _cursorIndexOfIsCustomConfigurable = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustomConfigurable");
          final int _cursorIndexOfActiveStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "activeStatus");
          final List<ProductVariantEntity> _result = new ArrayList<ProductVariantEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ProductVariantEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final String _tmpVariantCode;
            _tmpVariantCode = _cursor.getString(_cursorIndexOfVariantCode);
            final String _tmpVariantName;
            _tmpVariantName = _cursor.getString(_cursorIndexOfVariantName);
            final long _tmpMaterialId;
            _tmpMaterialId = _cursor.getLong(_cursorIndexOfMaterialId);
            final String _tmpDimensions;
            _tmpDimensions = _cursor.getString(_cursorIndexOfDimensions);
            final String _tmpUnitOfMeasure;
            _tmpUnitOfMeasure = _cursor.getString(_cursorIndexOfUnitOfMeasure);
            final double _tmpUnitPrice;
            _tmpUnitPrice = _cursor.getDouble(_cursorIndexOfUnitPrice);
            final boolean _tmpIsCustomConfigurable;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCustomConfigurable);
            _tmpIsCustomConfigurable = _tmp != 0;
            final boolean _tmpActiveStatus;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfActiveStatus);
            _tmpActiveStatus = _tmp_1 != 0;
            _item = new ProductVariantEntity(_tmpId,_tmpProductId,_tmpVariantCode,_tmpVariantName,_tmpMaterialId,_tmpDimensions,_tmpUnitOfMeasure,_tmpUnitPrice,_tmpIsCustomConfigurable,_tmpActiveStatus);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
